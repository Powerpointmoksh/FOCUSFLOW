# FocusFlow Android starter project

A small native Android Java starter for Android 6.0+ (tested target configuration: Android 13 / API 33). It includes a lavender UI, study stopwatch, locally saved elapsed time, basic to-do list, and a 30-minute notification reminder.

## Build
Open this folder as an Android Gradle project in an Android-compatible IDE, or build with Android SDK + Gradle using `gradle assembleDebug`. Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important limitations
- This is source code, not a prebuilt APK. A compatible Android build environment is required to compile it.
- The current starter's to-do items and timer are stored locally. The timer's persisted total is a simple cumulative counter, not a full session-history database.
- Real app blocking is not implemented. Android app blocking needs a carefully designed, user-enabled foreground monitoring mechanism and permissions. Accessibility services are restricted by Android/Google Play policy and should not be repurposed casually; this starter deliberately does not request those permissions.
- Reminder scheduling may require notification permission on Android 13. Exact-alarm access is device/settings dependent; this starter uses an inexact alarm.

## Optional phone-only cloud build with GitHub Actions

The project includes `.github/workflows/build-apk.yml`. If you upload the project contents to a GitHub repository on the `main` branch, GitHub Actions can build a debug APK in the cloud. In the repository, open **Actions** → **Build FocusFlow APK** → latest successful run → **Artifacts** → download `FocusFlow-debug-apk`. Extract the ZIP to get `app-debug.apk`, then open it on your Android phone and allow installation from that source if Android asks.

A debug APK is for testing, not Play Store release. Keep the GitHub repository private if you do not want the source public.
