# Roblox Dashboard

A clean, Material 3 Android app for managing multiple Roblox accounts. **This is an account manager / launcher, NOT a multi-instance tool.**

## Features

- 🔐 **Secure credential storage** — Passwords encrypted with Android Keystore (AES-256-GCM)
- 🚀 **Quick launch** — One-tap opens Roblox via deep links (`roblox://`)
- 📊 **Account dashboard** — Shows username, display name, Robux balance, Premium status, avatar, friend count
- 🔄 **Auto-refresh** — Fetches live data from Roblox public APIs
- 🏷️ **Tags & custom names** — Organize accounts with tags (main, alt, trading, etc.)
- 🌙 **Dark/Light theme** — Follows system or force Roblox-red accent
- 📱 **Material 3 UI** — Clean, modern, accessible

## What This Does NOT Do

| ❌ Not Supported | Reason |
|------------------|--------|
| Run multiple Roblox instances simultaneously | Android sandboxing + Roblox Hyperion anti-cheat |
| Auto-login / cookie injection | Roblox blocks automated login; requires manual sign-in |
| Account switching without logout | Android doesn't allow clearing another app's data |
| Bypass 2FA / captcha | Security features intentionally not bypassable |

## How It Works

1. **Add account** → Enter username/password → Stored encrypted in local database
2. **Tap account** → Launches official Roblox app via `roblox://` deep link
3. **Pull to refresh** → Fetches Robux, Premium, avatar, friends from Roblox APIs
4. **Long press** → Edit display name, tags, or delete

## Building

### Prerequisites
- Android Studio Koala (2024.1.1) or later
- JDK 17+
- Android SDK 34

### Steps
```bash
# Clone/open in Android Studio
# Or build from command line:
./gradlew assembleDebug
```

### APK Location
`app/build/outputs/apk/debug/app-debug.apk`

## Architecture

```
RobloxDashboard/
├── data/
│   ├── api/           # Retrofit services for Roblox endpoints
│   ├── local/         # Room database (AccountDao, AppDatabase)
│   ├── model/         # Data classes (Account, RobloxUser, etc.)
│   └── repository/    # AccountRepository (single source of truth)
├── ui/
│   ├── component/     # Reusable Compose components (AccountCard, Dialogs)
│   ├── screen/        # MainScreen, MainViewModel
│   └── theme/         # Material 3 theme (colors, typography, shapes)
└── util/
    ├── CryptoUtil.kt  # Android Keystore encryption
    └── DeepLinkLauncher.kt # Roblox deep link handling
```

## Roblox API Endpoints Used

| Endpoint | Purpose |
|----------|---------|
| `GET /v1/users/authenticated` | Get current user ID from cookie |
| `GET /v1/user/currency` | Robux balance |
| `GET /v1/user/premium` | Premium status |
| `GET /v1/users/{id}/avatar` | Avatar image URL |
| `GET /v1/users/{id}/friends/count` | Friend count |
| `GET /v1/users/{id}/groups` | Group memberships |

All requests use the `.ROBLOSECURITY` cookie for authentication.

## Security

- **Passwords never leave the device** — Only used to construct `.ROBLOSECURITY` cookie for API calls
- **AES-256-GCM encryption** — Keys generated in Android Keystore (hardware-backed when available)
- **No network calls except to Roblox** — No analytics, no telemetry, no third-party servers
- **ProGuard/R8 enabled** — Release builds are obfuscated

## Customization

### Change accent color
Edit `ui/theme/Theme.kt`:
```kotlin
private val RobloxRed = Color(0xFFYOUR_COLOR)
```

### Add more account fields
1. Update `Account` entity in `data/model/Account.kt`
2. Add migration in `AppDatabase` (increment version)
3. Update `AccountCard` and `AddAccountDialog`

## Troubleshooting

| Issue | Fix |
|-------|-----|
| "Roblox not installed" | App detects missing package, offers Play Store link |
| Deep link doesn't work | Ensure Roblox app is updated; try `roblox://home` manually |
| API returns 401/403 | Cookie expired; re-enter password in app |
| Build fails | Sync Gradle, invalidate caches, check JDK 17+ |

## License

MIT — Use freely for personal projects.

## Disclaimer

This app is **not affiliated with Roblox Corporation**. "Roblox" is a trademark of Roblox Corporation. This tool only uses public APIs and standard Android deep links. Use responsibly and respect Roblox's Terms of Service.