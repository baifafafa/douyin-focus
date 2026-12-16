## What this fork changes

This fork is based on **douyin-focus 2.1.0** by the original author [@HackwoodL](https://github.com/HackwoodL). It does only one thing: **turns the previously uncontrollable log spam into a configurable logging policy**.

### Logging switch

Go to Settings → **Insights** → **Log output policy**. Three modes are available:

| Mode | Behavior |
|---|---|
| **Off** | `i / d / e` are all silent; nothing is output to logcat or LSPosed logs |
| **Errors only (default)** | Only `e()` is output; `i / d` are silent. This is the default after upgrading, so there is no sudden log spam |
| **Verbose** | Outputs `i / d / e` for debugging |

In **Verbose** mode, a **"Keep at most N entries"** option appears (presets: 0 / 50 / 100 / 200 / 500; `0` means unlimited). After the limit is reached, logging goes silent until the mode is toggled again or the host process is restarted.

### Modified files

| File | Change |
|---|---|
| `core/model/ModuleConfig.kt` | Added `LogMode` enum, `logMode` / `logMaxEntries` fields and defaults, and `sanitized()` normalization |
| `ipc/BridgeContract.kt` | Added `KEY_LOG_MODE` / `KEY_LOG_MAX_ENTRIES`, and added logging fields to `configToBundle` / `bundleToConfig`; also fixed `dailyMaxMinutes` / `dailyMaxSessions` not being passed through the Bundle |
| `ipc/LocalStore.kt` | Added logging field read/write in `readConfig()` / `writeConfig()` |
| `XLog.kt` | Rewritten to control output by `LogMode`; default `NORMAL` only outputs `e()`; `VERBOSE` mode supports the `logMaxEntries` limit |
| `hook/HostBridgeClient.kt` | Calls `XLog.configure(...)` after config hot-sync, before emitting logs |
| `SettingsActivity.kt` | Applies logging policy on startup, config update, and ADB control intent; replaced bare `android.util.Log.i` with `XLog.i` |
| `ui/screens/InsightsTab.kt` | Added log mode selection and the "Keep at most N entries" option under "App Settings & Diagnostics" |
| `ui/MainScreen.kt` | Passes logging config callbacks to `InsightsTab` |
| `core/i18n/AppStrings.kt` | Added Chinese/English strings for the logging switch |

**Other files are unchanged.** The `XLog.i/d/e` call signatures remain the same, so existing hook code does not need adjustment.

### Compatibility

- The default logging mode is **Errors only**. No functional logic is changed; only log output is reduced.
- The mode can be switched live in Settings. The host process applies the new logging policy on the next config hot-sync (up to about 1.5 seconds, depending on the `HostBridgeClient` version-check throttle).
- ADB / script control is also supported:

```bash
am start -n io.github.hackwoodl.douyinfocus/.SettingsActivity \
  --es log_mode verbose \
  --ei log_max_entries 200