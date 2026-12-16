package com.thbo.app

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#0b0f17"))
        setContentView(web)

        val s = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.allowFileAccess = true

        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(Bridge(web), "Android")
        web.loadUrl("file:///android_asset/index.html")
    }

    /** Native network bridge: fetches market data (avoids WebView CORS limits). */
    class Bridge(private val web: WebView) {
        private val allowed = setOf("query1.finance.yahoo.com", "query2.finance.yahoo.com")

        @JavascriptInterface
        fun get(url: String, id: String) {
            Thread {
                val result = try {
                    val u = URL(url)
                    if (u.protocol != "https" || !allowed.contains(u.host)) {
                        "{\"error\":\"Blocked host\"}"
                    } else {
                        val c = u.openConnection() as HttpURLConnection
                        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) ThBo/1.0")
                        c.setRequestProperty("Accept", "application/json")
                        c.connectTimeout = 15000
                        c.readTimeout = 15000
                        val code = c.responseCode
                        val stream = if (code in 200..299) c.inputStream else c.errorStream
                        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
                        if (code in 200..299) text else "{\"error\":\"HTTP $code - symbol not found or rate limited\"}"
                    }
                } catch (e: Exception) {
                    val m = (e.message ?: "network error").replace("\"", "'")
                    "{\"error\":\"$m\"}"
                }
                val b64 = Base64.encodeToString(result.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                web.post { web.evaluateJavascript("window.__cb('$id','$b64')", null) }
            }.start()
        }
    }
}
