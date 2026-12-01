PRO TRADING DESK — ANDROID STUDIO PROJECT

This is an Android WebView app project wrapping the Pro Trading Dashboard.
The app requests Yahoo Finance chart data natively and serves it to the dashboard
at /api/chart, so it does not require the separate Python server when running as
an installed Android app.

BUILD APK
1. Install Android Studio on a computer.
2. Open this folder (ProTradingAndroid) in Android Studio.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Android Studio creates the APK under:
   app/build/outputs/apk/debug/app-debug.apk
6. Transfer app-debug.apk to your Android phone and install it.
   You may need to allow installation from that file manager.

NOTES
- This environment has no Android SDK or Gradle installation, so a compiled APK
  cannot be generated or verified here. This ZIP is the complete Android Studio
  project source, not an APK.
- Yahoo Finance may throttle, delay, or deny data. This is not an official
  exchange real-time feed.
- Trading signals are educational only. No orders are placed.
- 
