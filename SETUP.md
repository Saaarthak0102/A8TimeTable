# A8 Grid v2 — Setup Guide

No Android Studio is required — GitHub Actions builds and signs the APK automatically.

---

## 1. Create your signing keystore (one time only)

Install **Java JDK 17**, then generate a keystore **outside the repo**:

```bash
keytool -genkeypair -v -keystore a8widget.jks -keyalg RSA -keysize 2048 -validity 10000 -alias a8widget
```

Back up `a8widget.jks` + its passwords in a password manager. Never commit it to Git.

Convert to Base64:
- **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("a8widget.jks")) | Set-Clipboard`
- **macOS / Linux:** `base64 -w 0 a8widget.jks`

Add these 4 repository secrets (**Settings → Secrets and variables → Actions**):
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS` (`a8widget`)
- `ANDROID_KEY_PASSWORD`

---

## 2. Build & download the APK

1. Push to GitHub (or run **Actions → Build Android App & Widget → Run workflow**).
2. Download the **`a8-grid-widget-apk`** artifact and unzip to get **`app-release.apk`**.

---

## 3. Install on your phone

1. Copy `app-release.apk` to your phone and tap it in **Files** (allow *Install unknown apps*).
2. USB fallback: `adb install -r app-release.apk`.
3. Open **A8 Grid** → pick **Sarthak** → tap **Add widget** (4×2) → tap **Battery settings** → set **Unrestricted**.

---

## 4. Sending the APK to Pratyaksh

1. Send the exact same **`app-release.apk`** file to Pratyaksh (WhatsApp, Drive, etc.).
2. He installs it (allowing *Install unknown apps*).
3. On first launch, he taps **Pratyaksh** instead of Sarthak → pins the 4×2 widget → sets Battery to **Unrestricted**.
4. Both phones receive the exact same signed APK; each stores its own profile locally in `SharedPreferences`.

---

## 5. Editing a profile or timetable

Edit [`schedule.json`](schedule.json) at the repo root:
- Add any new course under `SUBJECTS` with `short`, `full`, and `code`.
- Under `PROFILES.<name>`:
  - `remove`: list of subject keys to drop from the base `SCHEDULE`.
  - `add`: entries with `day`, `start`, `end`, `type`, `kind`, `subj`, `venue`.
- Commit and push → GitHub Actions validates **both profiles** (all subjects exist, zero overlaps), rebuilds the signed APK, and bumps `versionCode`.
- Install the new APK over the existing one (no uninstall needed).

---

## 6. Troubleshooting

- **Widget not updating:** Set Battery usage to **Unrestricted** in A8 Grid → Battery settings, then tap **Refresh widget**.
- **Signature mismatch:** Keep using the original `a8widget.jks` secrets so updates install over older versions.
- **Wrong time/day:** Ensure Automatic date, time & timezone (`Asia/Kolkata`) are enabled.
- **Widget says "Open A8 Grid to set up":** Tap the widget and choose a profile on the onboarding screen.
