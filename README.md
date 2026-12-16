# Th$Bo – Market Analyzer (Android)

Pulls live chart data (stocks, ETFs, crypto, forex, indices) from Yahoo Finance and produces
BUY / SELL / HOLD signals using SMA20/50, RSI, MACD, Bollinger Bands, ATR and volume.

## Get the APK via GitHub
1. Create a new GitHub repo (e.g. `thbo`) and push this folder to the `main` branch.
2. Open the repo's **Actions** tab – "Build Th$Bo APK" runs automatically (≈3–5 min).
3. Download `ThBo.apk` from the repo's **Releases** page (or the run's Artifacts).
4. On your phone: allow "Install unknown apps" for your browser/files app, open the APK, install.

Command line:
    git init && git add . && git commit -m "Th\$Bo"
    git branch -M main
    gh repo create thbo --public --source=. --push
