# Signed APK preparation

The first release uses application ID `com.example.fitness`, version name `1.0`,
version code `1`, and requires Android 12 (API 31) or newer. Minification remains
disabled. This guide describes direct APK distribution; no Play Store account
is required.

## Build prerequisites

1. Open this checkout in Android Studio.
2. Use JDK 17 or 21 as the Gradle JDK. The wrapper supplies Gradle 8.13.
3. Install Android SDK Platform 36 using SDK Manager and let Gradle install its
   required build tools.
4. Put the existing Firebase project's Android configuration at
   `app/google-services.json`. Its package name must be `com.example.fitness`.
5. Sync the project, then run `./gradlew :app:assembleDebug :app:lintRelease`.

## Create the release key privately

1. Choose **Build > Generate Signed Bundle / APK > APK** and select module `app`.
2. Choose **Create new** for the keystore. Store it outside the Git checkout in a
   private folder. Use key alias `trenvo` and a validity of at least 25 years.
3. Enter the keystore and key passwords privately in Android Studio. Do not put
   them in source files, chat, screenshots, or shell commands.
4. Back up the keystore and save the passwords in a password manager. Future
   updates must use this same signing key.
5. Record the public certificate fingerprints using the keystore certificate
   viewer or `keytool -list -v -keystore /path/to/trenvo-release.jks -alias trenvo`.
   Let `keytool` prompt for the password.

## Configure Firebase for the release certificate

1. Open the existing Firebase project's settings and find its Android app for
   `com.example.fitness`.
2. Add the release certificate's SHA-1. Keep the debug SHA-1 as well.
3. Confirm Google is enabled under Authentication's sign-in providers.
4. Download the refreshed `google-services.json` into `app/`.
5. Complete the signing wizard with build variant **release**. Rebuild if the
   Firebase configuration changed after the first APK was generated.

Reference: [Firebase Google sign-in setup](https://firebase.google.com/docs/auth/android/google-signin)
and [Android app signing](https://developer.android.com/studio/publish/app-signing).

## Verify the APK

Use the SDK build tools' `apksigner verify --verbose --print-certs <apk>` to
confirm the signature and compare its certificate with the release key. Use
`aapt dump badging <apk>` to check package, version, and SDK requirements;
the release APK must not report `application-debuggable`.

On a separate Android 12+ device or emulator with Google Play services, check:

- Fresh installation and launch.
- Google sign-in using a test account, including a sign-out/sign-in cycle.
- Create a custom exercise and a workout; record sets, reps, and weight.
- Complete the workout and inspect history and streak/dashboard data.
- Navigate back from the workout list and detail screens.
- Restart the app and check that saved data remains available.
- Reinstall the same signed APK as an update without clearing data and check
  that saved workouts remain available.

Do not uninstall the daily-use app just to test a new signing key. A debug-signed
installation cannot be updated directly with a differently signed release APK.
The current Room configuration also permits destructive migrations; cloud data
must not be assumed to be a complete backup of local workouts.

## Distribution handoff

After verification, copy the signed APK as `trenvo-1.0.apk` and generate its SHA-256
checksum with `sha256sum trenvo-1.0.apk`. Record the source commit, signing
certificate fingerprint, and actual manual test results with the artifact.

Recipients need Android 12+ and must allow installation from the browser or file
manager used to open the APK. Google sign-in needs an internet connection and
Google Play services. Keep the APK and any keystore out of source commits.

A GitHub Release can be published later. Do not describe a release as tested or
published until the corresponding checks or publishing steps have completed.
