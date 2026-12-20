# Trade With Sudarshan

**Founder:** Abhishek  
**Application ID:** `com.aistudio.tradesudarshan.kqvrmx`  
**Support WhatsApp:** [+91 8955123624](https://wa.me/918955123624)

## Architecture & Mode Honesty

- **Platform:** Native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Navigation Compose**, **Room**, and **DataStore Preferences**.
- **Paper Trading Simulation:** All indices (`NASDAQ`, `NYSE`, `S&P 500`, `Dow Jones`), quotes, OHLC candles, virtual cash (`$100,000.00`), orders, and P&L calculations are strictly simulated reference data. Real-money trading, deposits, and withdrawals are disabled pending licensed integrations and regulatory approvals.
- **Firebase Status:** Because Firebase setup was declined during initial provisioning, **no fake `google-services.json`, project ID, or credentials exist**. The app genuinely inspects runtime resources and runs cleanly in isolated **Local Device Mode** (with salted `PBKDF2WithHmacSHA256` password hashing) until you connect a real Firebase project.

## Screens Included

1. Splash Screen
2. Welcome Screen
3. Login
4. Registration
5. Forgot Password (local phone+email verification with console setup notice)
6. Home Dashboard
7. Market Overview
8. NASDAQ
9. NYSE
10. S&P 500
11. Dow Jones
12. Trading Charts (Interactive Compose `Canvas` Candlestick & Area charts, MA5 overlay, touch crosshair)
13. Paper Trading (BUY/SELL, MARKET/LIMIT, validation, confirmation modal)
14. Watchlist
15. Portfolio (Allocation Donut Chart + Open Positions)
16. Trading History
17. User Profile
18. Edit Profile (Android Zero-Permission Photo Picker via `PickVisualMedia`)
19. Notifications
20. Help & Support (WhatsApp `+91 8955123624`, Copy Number, SMS fallback, FAQ)
21. Settings (Chart style, MA5, Alerts, Simulated Replay toggle, Reset Portfolio, Firebase Setup Checklist, Delete Account)
22. Logout (confirmation dialog clearing session)

## Manual Firebase Setup (Optional Future Upgrade)

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app using package name **`com.aistudio.tradesudarshan.kqvrmx`** and your signing SHA-1/SHA-256 fingerprints.
3. Download the genuine `google-services.json` and place it at `app/google-services.json` (do not commit sensitive keys publicly; use GitHub Secret `GOOGLE_SERVICES_JSON_B64` for CI).
4. Enable **Firebase Authentication** (Email/Password and/or Google Sign-In) and **Cloud Firestore**.
5. Uncomment the Firebase dependencies inside `app/build.gradle.kts`.
6. Deploy the hardened zero-trust rules template from `firestore.rules` at the repository root.

## Build & Test Commands

```bash
./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :app:assembleDebug --stacktrace
```
