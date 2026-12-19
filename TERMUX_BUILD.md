# Termux-Only Build Guide

**Build and install Roblox Dashboard entirely on your Android device — no PC required.**

---

## Prerequisites

- Android 7.0+ (API 24+)
- **Termux** (from F-Droid or GitHub — **NOT Play Store**, outdated)
- ~2 GB free storage
- Internet connection (for Gradle + dependencies download)

---

## Step 1: Install Termux (Correct Version)

```bash
# Option A: F-Droid (recommended)
# 1. Install F-Droid APK from f-droid.org
# 2. Open F-Droid → Search "Termux" → Install
# 3. Also install "Termux:API" and "Termux:Widget" if prompted

# Option B: GitHub (direct APK)
# https://github.com/termux/termux-app/releases/latest
# Download: termux-app_v0.119.1-beta+apt-android-7.apk (or latest)
```

⚠️ **Do NOT use Play Store version** — it's years behind and broken.

---

## Step 2: Initial Termux Setup

Open Termux and run:

```bash
# Update packages
pkg update && pkg upgrade -y

# Install build dependencies
pkg install -y \
    openjdk-17 \
    gradle \
    android-tools \
    git \
    wget \
    unzip \
    python3

# Verify installations
java -version
# Should show: openjdk version "17.x.x"

gradle -v
# Should show: Gradle 8.x

adb version
# Should show: Android Debug Bridge version 1.0.x
```

---

## Step 3: Get the Project on Your Device

### Option A: Clone from Git (if you pushed to GitHub/GitLab)

```bash
cd ~
git clone https://github.com/YOUR_USERNAME/RobloxDashboard.git
cd RobloxDashboard
```

### Option B: Copy from PC via ADB (if project is on your computer)

```bash
# On your PC (with USB debugging enabled on phone):
adb push /path/to/RobloxDashboard /sdcard/Download/

# In Termux:
cp -r /sdcard/Download/RobloxDashboard ~/
cd ~/RobloxDashboard
```

### Option C: Download ZIP from GitHub

```bash
cd ~
wget https://github.com/YOUR_USERNAME/RobloxDashboard/archive/refs/heads/main.zip
unzip main.zip
mv RobloxDashboard-main RobloxDashboard
cd RobloxDashboard
```

---

## Step 4: Accept Android SDK Licenses

```bash
# This is REQUIRED or build will fail
yes | sdkmanager --licenses

# If sdkmanager not found:
# It's in android-tools, but you may need to set ANDROID_HOME
export ANDROID_HOME=$PREFIX/opt/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools

# Then run again:
yes | sdkmanager --licenses
```

You'll see prompts — type `y` and Enter for each.

---

## Step 5: Configure Gradle (First Run — Slow)

```bash
# Make gradlew executable
chmod +x gradlew

# First run downloads Gradle 8.5 + all dependencies (~200-500 MB)
# This takes 5-15 minutes depending on connection
./gradlew --version
```

Wait for it to finish. You'll see "BUILD SUCCESSFUL".

---

## Step 6: Build Debug APK

```bash
# Build (first build: 3-10 minutes; subsequent: 30-60 seconds)
./gradlew assembleDebug
```

**Output:** `app/build/outputs/apk/debug/app-debug.apk`

---

## Step 7: Install to Device

```bash
# Install (requires "Install unknown apps" permission for Termux)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If "Install unknown apps" blocked:
1. Settings → Apps → Termux → Install unknown apps → Allow

---

## Step 8: Launch

- Open app drawer → **"Roblox Dashboard"**
- Or from Termux: `adb shell am start -n com.robloxdashboard/.MainActivity`

---

## Troubleshooting

| Error | Fix |
|-------|-----|
| `java: not found` | `pkg install openjdk-17` |
| `gradle: not found` | `pkg install gradle` |
| `SDK location not found` | `export ANDROID_HOME=$PREFIX/opt/android-sdk` |
| `Licenses not accepted` | `yes \| sdkmanager --licenses` |
| `OutOfMemoryError` | Add to `gradle.properties`: `org.gradle.jvmargs=-Xmx2048m` |
| `Compilation failed` | Check JDK 17 (not 11/21): `java -version` |
| `Network timeout` | Retry; Gradle caches deps after first success |
| `adb: device not found` | Enable USB debugging, or use `adb connect localhost:5555` (Termux:API) |

---

## Speed Up Subsequent Builds

```bash
# Enable Gradle daemon (stays in memory)
echo "org.gradle.daemon=true" >> gradle.properties
echo "org.gradle.parallel=true" >> gradle.properties
echo "org.gradle.caching=true" >> gradle.properties
echo "org.gradle.configureondemand=true" >> gradle.properties
```

---

## Build Release APK (Optional)

```bash
# Generate keystore (one time)
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key

# Create keystore.properties (DON'T commit this!)
cat > keystore.properties << EOF
storePassword=your_store_password
keyPassword=your_key_password
keyAlias=my-key
storeFile=my-release-key.jks
EOF

# Build release
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

---

## Updating the App Later

```bash
cd ~/RobloxDashboard
git pull  # or re-copy from PC
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## File Locations Reference

| File | Location |
|------|----------|
| Termux home | `~` = `/data/data/com.termux/files/home` |
| Project | `~/RobloxDashboard` |
| Debug APK | `~/RobloxDashboard/app/build/outputs/apk/debug/app-debug.apk` |
| Gradle cache | `~/.gradle` |
| Android SDK | `$PREFIX/opt/android-sdk` |
| Keystore (if created) | `~/RobloxDashboard/my-release-key.jks` |

---

## Minimal One-Liner (After First Setup)

```bash
cd ~/RobloxDashboard && ./gradlew assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Need Help?

- Termux Wiki: https://wiki.termux.com
- `#termux` on Libera.Chat IRC
- r/termux on Reddit