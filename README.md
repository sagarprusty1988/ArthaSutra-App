# ArthaSutra-App

Android companion & setup app (`.apk`) for **[ArthaSutra-Agent](https://github.com/sagarprusty1988/ArthaSutra-Agent)** — a clean wrapper consuming the live Cloudflare Worker (`https://arthasutra-agent.ai-nivesh-saathi.workers.dev`) without modifying the backend.

## Features
- **Register / Login with Google (PKCE OAuth):** Automatically exchanges for a 30-day `as_tok_...` MCP Bearer token stored securely in `EncryptedSharedPreferences`, plus manual email/password login.
- **Profile & One-Click AI App Setup:** View user profile, toggle enabled agent checkboxes, 1-click copy/open setup for **Claude**, **Gemini**, and **ChatGPT**, configure notification routing (`gmail.send`, WhatsApp `wa.me` / Cloud / Twilio, Telegram), and send test alerts.
- **Watchlist:** View all tracked NSE/BSE stocks with live quotes, target triggers, add/remove symbols, and 1-tap **Open in Kite**.
- **History Tracker:** Notification delivery log (with clickable `wa.me` / `mailto:` links), portfolio movement signals, and thesis notes.
- **Kite Sync (Optional):** Connect Zerodha Kite inside the app, **Sync from Kite** for live equity/MF holdings & margins, or manage manual holdings with 1-tap **Sync to Kite / Coin** handoff links.

## Build APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```
Or download the latest `ArthaSutra-App-debug-apk` artifact from the **Actions** tab on GitHub.
