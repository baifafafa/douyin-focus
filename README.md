## 仅说我改动的功能

本改版基于原作者@HackwoodL的 **douyin-focus 2.1.0**，只做了一件事：**把原先不可控的海量日志，改成可配置的日志策略**。

### 日志开关

设置页 →「统计与诊断」→「日志输出策略」，提供三种模式：

| 模式 | 行为 |
|---|---|
| **关闭日志** | `i / d / e` 全部静默，logcat 与 LSPosed 日志都不输出 |
| **仅错误（默认）** | 只输出 `e()`，`i / d` 静默。升级后默认就是这个模式，不会突然被日志刷屏 |
| **收集全部** | 输出 `i / d / e`，用于排障 |

在「收集全部」模式下，还会出现 **「仅保留 N 条日志」** 选项（预设 0 / 50 / 100 / 200 / 500，`0` 表示不限制）。超过设定条数后自动静默，直到重新切换模式或重启宿主进程。

### 修改的文件

| 文件 | 改动 |
|---|---|
| `core/model/ModuleConfig.kt` | 新增 `LogMode` 枚举、`logMode` / `logMaxEntries` 字段及默认值、`sanitized()` 归一化 |
| `ipc/BridgeContract.kt` | 新增 `KEY_LOG_MODE` / `KEY_LOG_MAX_ENTRIES`，`configToBundle` / `bundleToConfig` 补充日志字段；顺手修复 `dailyMaxMinutes` / `dailyMaxSessions` 未通过 Bundle 传递的问题 |
| `ipc/LocalStore.kt` | `readConfig()` / `writeConfig()` 增加日志字段读写 |
| `XLog.kt` | 重写为按 `LogMode` 控制输出；默认 `NORMAL` 只输出 `e()`；`VERBOSE` 模式下支持 `logMaxEntries` 限制条数 |
| `hook/HostBridgeClient.kt` | 配置热同步后先调用 `XLog.configure(...)`，再输出日志 |
| `SettingsActivity.kt` | 启动、配置更新、ADB control intent 时应用日志策略；将裸 `android.util.Log.i` 改为 `XLog.i` |
| `ui/screens/InsightsTab.kt` | 在「应用设置与诊断」里增加日志模式选择和「仅保留 N 条」选项 |
| `ui/MainScreen.kt` | 向 `InsightsTab` 传递日志配置回调 |
| `core/i18n/AppStrings.kt` | 增加日志开关相关中英文文案 |

**其他文件未改**。`XLog.i/d/e` 的调用签名保持不变，现有 Hook 代码不需要调整。

### 兼容性

- 默认日志模式为 **仅错误**，不改变原有功能逻辑，只是减少日志输出。
- 可通过设置页实时切换，宿主进程会在下一次配置热同步时应用新的日志策略（最多约 1.5 秒，取决于 `HostBridgeClient` 的版本检查节流）。
- 也支持 ADB / 脚本控制：

```bash
am start -n io.github.hackwoodl.douyinfocus/.SettingsActivity \
  --es log_mode verbose \
  --ei log_max_entries 200

  许可证与致谢
本仓库是 HackwoodL/douyin-focus 的修改版，基于 2.1.0 版本。原项目作者为 HackwoodL，所有原始代码版权归原作者所有。
原项目许可证：LICENSE（请以原仓库实际许可证为准）
本改版仅新增可配置日志功能，其余代码未做改动
若原作者认为本仓库不妥，可随时联系我下架2596831563@qq.com

与原仓库的关系
这不是官方版本，是个人修改版。
日志功能已经整理成完整改动，如有需要可以向原仓库提交 PR。
如果你只是想用原版，请直接前往 HackwoodL/douyin-focus。