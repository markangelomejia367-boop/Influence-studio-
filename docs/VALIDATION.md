# Validation record

Updated December 23, 2026.

Completed:
- JavaScript syntax checks for `app.js` and `curriculum.js`.
- Curriculum tests: 16 unique lesson IDs, four distinct answer choices, valid correct-answer indices, source references, practice prompts and source limitations.
- State tests in a minimal DOM stub (5/5 passing): invalid backup schema rejected, duplicate/unknown lesson IDs removed, invalid answer indices excluded, Standard Android login gate lacks any preview/demo bypass, Demo Android flavor opens directly with a clear `DEMO BUILD · LOCAL PROGRESS` badge, and the dashboard includes the self-improvement path and `/ 16` total.
- Android builds verified with Gradle 8.11.1 wrapper (`./gradlew`) and Android SDK 36:
  - `assembleDemoDebug` (`app-demo-debug.apk`, 4.7 MB — under 150 MB ceiling)
  - `assembleStandardDebug` (`app-standard-debug.apk`, 4.7 MB — under 150 MB ceiling)
  - `bundleStandardRelease` (`app-standard-release.aab`, 1.3 MB — R8-minified, unsigned)
- Source files reviewed for separation of Google authentication and Drive authorization, native-only token handling, restricted WebView assets, `WebChromeClient` support for confirmation dialogs, display-cutout insets, local account partitioning, and explicit restore/deletion confirmation.

Not completed (requires your physical devices / Google Cloud setup):
- On-device UI, touch, rotation, display-cutout, and local persistence testing on Samsung Galaxy S26 Ultra and Samsung Galaxy S23+.
- Real Google Sign-In and Drive `appDataFolder` save/restore/delete end-to-end testing (requires configuring `GOOGLE_WEB_CLIENT_ID` and signing SHA-1 in Google Cloud).
- OAuth client configuration, upload key signing, store registration, Play submission, privacy publication or Google review.
- Per-device installed storage measurement on Android (APK download size is 4.7 MB; installed storage should be checked in Settings → Apps after installation).

Do not call this a tested production app. Test the Demo APK on your phones first, then complete Google OAuth setup and test the Standard build before any release.
