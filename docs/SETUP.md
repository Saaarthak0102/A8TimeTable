# DotSlot — Setup Guide

No Android Studio is required — GitHub Actions builds and signs the APK automatically.

---

## 1. Create your signing keystore (one time only)

Install **Java JDK 17**, then generate a keystore **outside the repo**:

```bash
keytool -genkeypair -v -keystore a8widget.jks -keyalg RSA -keysize 2048 -validity 10000 -alias a8widget
```

Back up `a8widget.jks` and its passwords in a password manager. Never commit it to Git.

Convert to Base64:
- **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("a8widget.jks")) | Set-Clipboard`
- **macOS / Linux:** `base64 -w 0 a8widget.jks`

Add these 4 repository secrets (**Settings → Secrets and variables → Actions**):
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS` (`a8widget`)
- `ANDROID_KEY_PASSWORD`

> Keeping the same keystore and `applicationId` (`com.sarthak.a8widget`) ensures updates install directly over previous builds without losing saved profile choices or placed widgets.

---

## 2. Build locally

Run unit tests and build a debug APK from the repo root:

```bash
./gradlew testDebugUnitTest assembleDebug
```

(On Windows: `.\gradlew.bat testDebugUnitTest assembleDebug`.)

For CI builds:
- Push to `main` or `rebrand` (or trigger **Actions → Build Android App & Widget → Run workflow**) to download the **`dotslot-apk`** artifact.
- Push a tag matching `v*` (e.g., `v2.0.0`) to also attach the signed APK to a **GitHub Release**.
- Keep the workflow filename `.github/workflows/android.yml` so `github.run_number` (used for `versionCode`) keeps increasing.

---

## 3. Install on your phone

1. Copy the APK to your phone and tap it in **Files** (allow *Install unknown apps*).
2. USB fallback: `adb install -r dotslot-*.apk`.
3. Open **DotSlot** → pick your profile → tap **Add widget** (4×2) → tap **Battery settings** → set **Unrestricted**.

To share with someone else using another profile, send the exact same signed APK; each phone stores its chosen profile locally in `SharedPreferences`.

---

## 4. Updating the timetable

Edit [`data/schedule.json`](../data/schedule.json):
- `SUBJECTS`: course entries with `short`, `full`, and `code`.
- `SCHEDULE`: base weekly timetable (`Mon`–`Sat`), 50-minute classes ending at `:50`.
- Commit and push → GitHub Actions validates all profiles (valid subject keys, zero overlaps), rebuilds the signed APK, and increments `versionCode`.

---

## 5. Adding a profile

Under `PROFILES` in [`data/schedule.json`](../data/schedule.json), add a new key with:
- `label`: display name shown in the app and exported PNG.
- `remove`: list of subject keys to drop from the base `SCHEDULE`.
- `add`: entries with `day`, `start`, `end`, `type`, `kind`, `subj`, and `venue`.

Add the profile button in `OnboardingScreen.kt` and `SettingsTab.kt`, add unit test coverage in `WidgetStateResolverTest.kt`, and run `./gradlew testDebugUnitTest`.

---

## 6. Troubleshooting

- **Widget not updating:** Set Battery usage to **Unrestricted** in DotSlot → Battery settings, then tap **Refresh widget**.
- **Signature mismatch:** Keep using the original `a8widget.jks` secrets so updates install over older versions.
- **Wrong time/day:** Ensure Automatic date, time, and timezone are enabled.
- **Widget says "Open DotSlot to set up":** Tap the widget and choose a profile on the onboarding screen.
