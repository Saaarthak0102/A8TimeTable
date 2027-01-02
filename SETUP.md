# A8 Grid — Android Widget Setup Guide

This guide is for installing the **A8 Grid** home-screen widget on your **CMF Phone 2 Pro (Nothing OS)** using GitHub Actions — no Android Studio required.

---

## 1. Create your signing keystore (one time only)

Android requires every update of an app to be signed with the **same keystore**. If you lose it, you will have to uninstall and reinstall the widget.

### What to install
Install **Java JDK 17** (includes `keytool`):
- **Windows:** `winget install EclipseAdoptium.Temurin.17.JDK`
- **macOS:** `brew install --cask temurin@17`
- **Linux (Ubuntu/Debian):** `sudo apt install openjdk-17-jdk`

Close and reopen your terminal, then verify:
```bash
keytool -help
```

### Generate the keystore
Run this command in a safe folder **outside the repo** (never commit `.jks` files to Git):

```bash
keytool -genkeypair \
  -v \
  -keystore a8widget.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias a8widget
```

Remember the **keystore password**, **key alias** (`a8widget`), and **key password** (you can use the same password for both).

### Back it up
Save `a8widget.jks` + its passwords in a password manager (Bitwarden, 1Password, or Google Drive private folder). Do **not** put it in GitHub.

### Convert the keystore to Base64
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("a8widget.jks")) | Set-Clipboard
  ```
- **macOS / Linux:**
  ```bash
  base64 -w 0 a8widget.jks
  ```

### Add GitHub Actions secrets
Open your repo on GitHub → **Settings** → **Secrets and variables** → **Actions** → **New repository secret**, and add these 4 secrets:

| Secret Name | Value |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | The Base64 string you copied above |
| `ANDROID_KEYSTORE_PASSWORD` | Your keystore password |
| `ANDROID_KEY_ALIAS` | `a8widget` |
| `ANDROID_KEY_PASSWORD` | Your key password |

---

## 2. Run the workflow and download the APK

1. Push your changes to GitHub (or go to the **Actions** tab → **Build Android Widget** → **Run workflow**).
2. Wait ~2–3 minutes for tests and the signed release build to finish with a green checkmark.
3. Click the finished workflow run → scroll to **Artifacts** → download **`a8-grid-widget-apk`**.
4. Unzip it on your computer or phone to get **`app-release.apk`**.

*(Note: If the signing secrets are not set yet, the APK will be unsigned and Android will refuse to install it. Add all 4 secrets and re-run.)*

---

## 3. Install the APK on your phone

1. Transfer `app-release.apk` to your phone (or download it directly in the phone browser from GitHub Actions).
2. Tap the APK file in **Files**.
3. When prompted, allow **Install unknown apps** for your file manager/browser.
4. Tap **Install**.

### Fallback: install via USB with `adb`
1. Enable **Developer options** (Settings → About phone → tap Build number 7 times) and turn on **USB debugging**.
2. Connect your phone via USB and run:
   ```bash
   adb install -r app-release.apk
   ```
   The `-r` flag keeps your widget placement when updating.

---

## 4. Add the widget and enable unrestricted battery

1. Open **A8 Grid** from your app drawer once (this refreshes the widget state).
2. Tap **Add widget** to pin the 4×2 widget directly — or long-press your home screen → **Widgets** → **A8 Grid** (4×2).
3. In **A8 Grid**, tap **Battery settings** → **Battery usage** → select **Unrestricted**.
   - On Nothing OS, this prevents the system from delaying exact class-boundary alarms in the background.
4. Tap **Refresh widget** once to verify it updates immediately.

---

## 5. Edit `schedule.json` and update the phone

1. Edit `schedule.json` at the repo root (both the web app and Android widget read from this single file).
2. Commit and push to GitHub.
3. Pushing a change to `schedule.json` automatically triggers **Build Android Widget** and bumps `versionCode`.
4. Download the new APK artifact and install it over the existing app (no need to uninstall).
5. The widget automatically refreshes on `MY_PACKAGE_REPLACED` and keeps your home-screen layout.

*(For the web app/PWA, `sw.js` uses network-first for `schedule.json`, so refreshing the page picks up edits immediately.)*

---

## 6. Optional local build

If you want to build on your own computer:
1. Install **JDK 17**, **Android SDK (API 35)**, and **Gradle 8.11.1**.
2. Make sure the two OFL fonts are placed in `android/app/src/main/res/font/` (`doto_static.ttf` and `instrument_serif.ttf`), and their licenses (`OFL_Doto.txt` and `OFL_InstrumentSerif.txt`) are placed in `android/app/src/main/assets/licenses/` (not inside `res/font/`, which only allows `.xml`, `.ttf`, `.ttc`, or `.otf`).
   - Doto is a variable font; generate a static round-dot instance with `fonttools`:
     ```bash
     pip install fonttools
     python -c "from fontTools.ttLib import TTFont; from fontTools.varLib.instancer import instantiateVariableFont; f=TTFont('Doto-VF.ttf'); instantiateVariableFont(f, {'wght': 700, 'ROND': 100}).save('android/app/src/main/res/font/doto_static.ttf')"
     ```
3. Run tests and build from `android/`:
   ```bash
   gradle testDebugUnitTest
   gradle assembleRelease
   ```
   (To generate the Gradle wrapper JAR locally, run `gradle wrapper --gradle-version 8.11.1` once.)

---

## 7. Troubleshooting

- **Widget not in the picker:** Open the **A8 Grid** app once, then restart the Nothing Launcher (or reboot the phone) and check Widgets again.
- **Widget not updating at class boundaries:**
  1. Open **A8 Grid** → **Battery settings** → set to **Unrestricted**.
  2. Check **Alarms & reminders** permission in app settings (Android 12/12L).
  3. Tap **Refresh widget** once after changing settings.
- **App not installed / signature mismatch:** The new APK was signed with a different keystore (or unsigned). Make sure the GitHub secrets match your original `a8widget.jks`. If you intentionally switched keystores, uninstall the old **A8 Grid** app first, then install the new APK.
- **Wrong time or day:** Check that your phone's date, time, and timezone are set to **Automatic** (`Asia/Kolkata`). Changing time/timezone automatically triggers a widget refresh.
