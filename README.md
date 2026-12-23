# Influence Studio — Android starter application

An original Android learning app about ethical persuasion, negotiation, listening, self-improvement, and recognizing manipulation. Version 0.1.0, prepared November 1, 2026.

## Included

- Responsive dark botanical interface, 16 lessons, scenario feedback, bookmarks, progress, source library.
- Google account sign-in using Android Credential Manager; no password collection.
- Separate Google Drive authorization; manual save, restore and deletion of a private app-data backup.
- Account-separated local progress. No ads, analytics, server database or embedded research-service credentials.
- Native Kotlin Android shell, local WebView assets, restricted navigation and network resources.
- GitHub Actions builds a debug APK and **unsigned** release AAB. Release publication is not automatic.

## Status and limits

The interface and curriculum can run now in a browser preview. The native Android project is source code, not a supplied APK. Android compilation, emulator/device execution, Google authentication and real Drive synchronization have not been verified in this environment (no Android SDK or configured OAuth project). Do not treat this package as a production release.

The creator's linked Google Drive does not authorize future app users. Each learner signs in and grants their own app-data permission. Your Drive can store this source package; it is not a multiuser database or a public content delivery service. This first version bundles its small curriculum and backs up progress only. It does not stream videos, auto-update lessons from Drive, or include a research search subscription.

The product does not promise mastery over other people or a scientifically validated personality score. Original exercises apply broad research themes; they have not been experimentally validated. See docs/RESEARCH.md for provenance and caveats.

## Explore on a computer

Open `app/src/main/assets/index.html` in a modern browser and select **Explore interface preview**. This mode never pretends to sign in or sync. If a browser restricts local asset loading, from the project root run:

    python3 -m http.server 8000

Then open `http://localhost:8000/app/src/main/assets/index.html`.

## Build Android

Open the project directory in Android Studio with JDK 17+ and Android SDK 36. The repository includes the Gradle 8.11.1 wrapper (`./gradlew` / `gradlew.bat`), so you can build directly from Android Studio, a terminal, or GitHub Actions:

    ./gradlew assembleDemoDebug       # Installs as "Influence Studio Demo" — opens immediately without Google OAuth
    ./gradlew assembleStandardDebug   # Installs as "Influence Studio" — requires Google Sign-In OAuth setup
    ./gradlew bundleStandardRelease   # Unsigned Play release AAB

- **Demo debug APK:** `app/build/outputs/apk/demo/debug/app-demo-debug.apk` (separate package `com.angelo.influence.demo`, local progress only — recommended for first testing on your Galaxy S26 Ultra and Galaxy S23+).
- **Standard debug APK:** `app/build/outputs/apk/standard/debug/app-standard-debug.apk` (`com.angelo.influence`, keeps Google Sign-In and private Drive backup requirements intact).
- **Release AAB:** `app/build/outputs/bundle/standardRelease/app-standard-release.aab` (requires upload signing before Google Play submission).

## Configure Google access

1. Create a Google Cloud project. Enable Google Drive API. Set up consent branding, audience, support contact, homepage and privacy policy.
2. Register an Android OAuth client for `com.angelo.influence` and the certificate SHA-1 for each signing key used (debug, upload if applicable, and Play app signing). The final application ID must be unique before store registration.
3. Create a Web OAuth client in the same project. Put its public client ID in your local Gradle user properties as `GOOGLE_WEB_CLIENT_ID=...apps.googleusercontent.com`. This is a public identifier; never embed a client secret.
4. In GitHub Actions set repository variable `GOOGLE_WEB_CLIENT_ID` to that same public Web client ID. Add test accounts while consent is in Testing.
5. Install on a device with Google Play services and Google account access. Test sign-in separately from each Drive operation. Drive scope: `https://www.googleapis.com/auth/drive.appdata`.
6. This app accepts Google accounts, including Gmail accounts. It does not read Gmail. It does not enforce an `@gmail.com` domain restriction; managed Google accounts can also work.

There is no developer-hosted account backend. If adding a server, verify Google ID tokens on the server and enforce authorization there; client sign-in is not sufficient protection for remote private resources.

## GitHub

The connected account had no accessible repositories. The connector available in this session cannot create a repository. No repository was created and no code was pushed. Create a private repository, then upload the extracted project (including `.github/workflows/android.yml`) or push with Git. The workflow builds artifacts for review; it does not publish to Play.

## Size

150 MB is a maximum release budget, not padding to a minimum of 100 MB. Bundled text and vector illustrations are small. No native engine, video library, or downloadable media pack is included. Source archive size, APK download size, AAB upload size and installed storage are different measurements. CI checks only a 150,000,000-byte debug APK ceiling. Before release also measure Play per-device delivery and Android installed app size; those remain unverified. Cloud backup cannot shrink code already installed on a phone.

## Validation

Run `node --test tests/curriculum.test.cjs`. Read docs/VALIDATION.md for checks completed in this session. Native and OAuth checks are still required. See docs/PLAY_RELEASE.md for publication preparation and docs/PRIVACY_DRAFT.md before any store listing.
