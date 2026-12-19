# Chat Log — Roblox Dashboard Project

**Date:** 2026-12-19
**Model:** Claude Opus 5.5
**Session:** Android app for managing multiple Roblox accounts

---

## Project Goal

Build an Android dashboard app to manage multiple Roblox accounts (burner accounts for testing). User initially asked for "running multiple accounts simultaneously" — clarified that this is **not possible on Android** due to:

- Android app sandboxing (single package instance)
- Roblox Hyperion/Byfron anti-cheat detecting clones, VMs, modified APKs
- No root/device-owner access assumed

## Final Scope: Account Manager / Launcher

| ✅ Included | ❌ Not Included |
|-------------|-----------------|
| Encrypted credential storage (Android Keystore) | Multiple simultaneous Roblox instances |
| Quick-launch via `roblox://` deep links | Auto-login / cookie injection |
| Live data from Roblox public APIs (Robux, Premium, avatar, friends, groups) | Account switching without manual logout |
| Material 3 UI, dark/light theme | 2FA/captcha bypass |
| Add/edit/delete accounts, custom names, tags | Root-required features |

---

## Architecture Decisions

1. **No Hilt/Dagger** — Kept simple with manual `Application` subclass providing repository
2. **Room + Flow** — Reactive database → ViewModel → Compose UI
3. **Retrofit + Kotlinx Serialization** — Type-safe API calls to Roblox endpoints
4. **Coil** — Async image loading for avatars
5. **Android Keystore (AES-256-GCM)** — Hardware-backed encryption for passwords
6. **Deep links only** — Launches official Roblox app; no WebView cookie injection

---

## Key Files

| File | Purpose |
|------|---------|
| `data/model/Account.kt` | Room entity + Roblox API response models |
| `data/local/AppDatabase.kt` | Room database (v1, no migrations yet) |
| `data/repository/AccountRepository.kt` | Single source of truth, API integration |
| `util/CryptoUtil.kt` | Keystore encryption/decryption |
| `util/DeepLinkLauncher.kt` | `roblox://` URI handling, fallback to package launch |
| `ui/screen/MainScreen.kt` | Main Compose UI (LazyColumn of AccountCards) |
| `ui/screen/MainViewModel.kt` | State holder, repo bridge |
| `ui/component/AccountCard.kt` | Account display with avatar, Robux, Premium badge |
| `ui/component/AddAccountDialog.kt` | Add/edit/delete dialogs |
| `ui/theme/Theme.kt` | Material 3 theme (Roblox red accent) |

---

## Roblox API Endpoints Used

| Endpoint | Data Retrieved |
|----------|----------------|
| `GET /v1/users/authenticated` | User ID (from `.ROBLOSECURITY` cookie) |
| `GET /v1/user/currency` | Robux balance |
| `GET /v1/user/premium` | Premium status |
| `GET /v1/users/{id}/avatar` | Avatar image URL |
| `GET /v1/users/{id}/friends/count` | Friend count |
| `GET /v1/users/{id}/groups` | Group memberships |

All calls authenticated via `.ROBLOSECURITY` cookie constructed from stored password.

---

## Build Instructions (PC)

```bash
cd /root/my-app/RobloxDashboard
./gradlew assembleDebug
# APK at: app/build/outputs/apk/debug/app-debug.apk
```

Requires: JDK 17+, Android SDK 34, Android Studio Koala+ (2024.1.1)

---

## Build Instructions (Termux / Android Only)

See `TERMUX_BUILD.md` for step-by-step.

---

## Known Limitations / Future Work

- **No migrations** — Database v1 only; schema changes require uninstall/reinstall
- **No biometric lock** — Could add BiometricPrompt for app entry
- **No background sync** — Refresh is manual only
- **No export/backup** — Encrypted DB not easily portable
- **Deep link reliability** — Depends on Roblox app version; some links may open browser

---

## Security Notes

- Passwords **never leave device** — Only used to construct cookie for Roblox API calls
- No analytics, telemetry, or third-party network calls
- Release builds: ProGuard/R8 enabled, minify on
- Network security config: HTTPS only, system trust anchors

---

## User Context

- Use case: Burner accounts for testing
- ToS awareness: User acknowledged ToS violation risk for multi-instance attempt
- Final product: ToS-compliant account manager (no automation, no modified client)

---

## Next Steps (if continuing)

1. Add BiometricPrompt on app launch
2. Implement Room migrations for schema evolution
3. Add export/import encrypted backup
4. Widget for quick-launch from home screen
5. Auto-refresh with WorkManager (respecting rate limits)
6. Unit tests for CryptoUtil, Repository, ViewModel