# 验证记录 — 当前版本0.7.0.2fixed

以下原始记录的版本为 `0.7.0.1fixed`，记录日期：2026-11-29，Asia/Shanghai，覆盖24个精确Minecraft正式版本的Fabric移植。当前 `0.7.0.2fixed` 的24目标完整构建、方法回归与归档校验已全部通过，结果见本文件末尾和 [VERSION_SUPPORT.md](VERSION_SUPPORT.md)。

2026-12-03 修复后的补充回归记录见本文件末尾；以下原始记录保留其当时的测试范围和日期。

## 已执行的检查

- 根 1.20.1 和独立 1.20 工程完整构建通过；各 1,522 条直接调用生产方法的断言通过。隔离 Fabric 运行各 23 条断言通过。最新真实菜单点击、配方、窑炉和葫芦隔离世界检查为 CREATE 19 / RESTART 16 条通过。
- 1.20.2–1.20.6 原始构建记录为每版 1,522 条生产方法断言、38 条 Fabric 加载断言和隔离世界 RESTART 12；2026-12-03 的 1.20.5 回归更新为 1,528 条。1.21、1.21.1 每版通过 1,522 条方法断言、38 条 Fabric 断言和 RESTART 35。
- 1.21.2–1.21.4 每版通过 1,522 条方法断言、38 条 Fabric 断言和 RESTART 142，真实检查六个职业的普通/实验交易表及游商普通/实验特殊物品池。1.21.5 当前回归为 1,555 条；1.21.6–1.21.7 原始回归为 1,522 条；1.21.8 当前回归为 1,527 条（早前补充笔记的 1,525 已被新增精确结果数量断言取代）。世界检查的原始记录为 RESTART 136。后四版的目标 API 不公开实验游商池字段/注册接口；普通特殊物品池与职业实验交易均有实际断言。
- 1.21.9–1.21.11 每版通过 1,474 条生产变换断言和 120 条真实 Fabric 世界断言，包括职业及游商实验交易、重复服务启动、配方加载和存档重启。
- 26.1、26.1.1、26.1.2、26.2 的原始验证记录为每版 1,474 条变换方法断言和 90 条真实 Fabric 世界断言。26.3 于 2026-12-03 的回归和隔离服务器测试结果见下方补充记录。早期 74/81 是历史验证数量。
- 根资源检查：5,946 份 JSON、33,237 处内部模型/材质引用和 40 个递归嵌套依赖检查通过。脚本黑盒回归 23 项通过，包含 PowerShell 5.1 / 7、预演、失败传播及复制一致性。
- 24 个目标的主包和 sources 全部通过 ZIP CRC、重复及大小写冲突、入口和 Mixin 类、正式 AW namespace、精确 Minecraft 和模组版本、许可证和第三方声明检查。测试模组与测试资源不进入正式产物。48 个文件已收集到 `release/verified-0.7.0.1fixed/`，旧版本SHA-256清单保留在该目录的 `SHA256SUMS.txt`；当前版本的机器可读索引见 `versions/release-artifacts.json`。执行 `python scripts/validate-matrix.py` 可重现完整检查；存在未构建目标时命令会失败。

## 世界与菜单证据的含义

隔离服务器只绑定 127.0.0.1，运行目录在各工程 build/ 内。维护者已明确接受 Mojang EULA 并授权这些新测试世界使用 eula=true。测试未读取、覆盖或升级用户正式存档。每次必须看到本次运行的 PASS marker；Minecraft 捕获异常后可能返回退出码 0，故不能只看退出码。

窑炉测试使用真实加载配方，检查输入各扣一次、完整产物数量、熔岩燃料空桶、保存及重启。存储测试包含嵌套事务、取消与提交、数据/组件敏感匹配、容量以及坏数据恢复。现代版本另覆盖坏中间物品不能导致后续槽位前移、超量存档的限制、20,000 tick 熔岩燃料和考古表加载后的权重。

1.20/1.20.1 的菜单测试通过 `AbstractContainerMenu.clicked` 调用真实点击路径，验证 Shift 空间不足不消费、完整领取、右键领取和接近堆叠上限的光标守恒。原版 ResultContainer 的 removeItem 返回完整配方结果，测试没有假设其按数量拆半。测试使用临时 Player，关闭测试覆盖死亡掉落分支，不替代在线 ServerPlayer 正常关闭或双玩家测试。

## 环境、警告与尚未覆盖范围

本机使用已存在的完整 Gradle 9.4.1；官方 Wrapper 下载在本网络曾超时。Wrapper 保留官方 HTTPS URL 和 SHA-256。构建使用 Java 21（旧版本目标）或 Java 25（26.x）；游戏运行最低 Java 按逐版矩阵设置。

用户指定的 0.7.0.1fixed 可被 Fabric 作为字符串加载，但不符合扩展 SemVer，Loader 有版本格式警告。根工程原包 Porting Lib 会输出缺失客户端 Mixin target 和空 global_loot_modifier_serializers registry 的日志；seat/travelling_merchant 缺少 DataFixer 也会记录 ERROR。当前已通过的世界检查没有因此中断，但不声称日志全零。较新适配仍有弃用/unchecked、JOML Unsafe、Loom Gradle 10 兼容提示，根工程生产编译已清理 unchecked。

客户端界面、真实双人竞争操作、可选 REI/Jade/Patchouli 组合、保护插件、旧正式存档迁移和性能 profiling 必须分别说明执行范围。没有对照性能数据，不宣称 TPS 或内存提升百分比。平台审核和收益权限不是构建检查的结论。

本地检查不等同于远端 GitHub Actions 成功。审阅分支的提交、推送、CI 和 Release 状态以实际操作记录为准；许可适用范围见 NOTICE.md 和 RELEASE.md。

## 1.20.1 实际客户端记录

2026-11-29 使用根工程 runClient 启动真实 1.20.1 Fabric 客户端，资源 atlas、模型和声音系统初始化完成，进入主菜单并连接 127.0.0.1 的隔离专用服务器。实际查看 Materials 和 Tools 创造分类，工具图标与木工台模型/界面可见；放入3个竹席，选择半砖配方，真实鼠标右键领取后背包槽9经服务器 `data get entity` 确认有2片竹席半砖，输入由3变2；关闭GUI后2个剩余原料正常退回。正常断线、退出客户端并保存关闭服务器。

这是一个真实客户端与专用服务器的单人连接，未验证双人竞争或可选REI/Jade/Patchouli组合，未把开发runClient当成所有目标正式包的客户端验收。原始证据在本地 build/client-smoke.log 和隔离服务器日志；控制台没有写出令牌。

## 26.3 客户端资源加载记录

修复 wind_chime 模型的原版纹理引用后，实际 26.3 客户端启动到主菜单；资源管理器重载完成。`versions/26.3/run/logs/latest.log` 未发现 Missing textures、Missing model 或 Failed to load texture 记录。该运行只确认客户端启动和资源加载，不代表其它版本客户端、游戏交互、多人或菜单功能已验收。

## 2026-12-03 修复回归

- root `regressionTest`：1,522 条生产行为断言通过。
- 1.20.5 `regressionTest`：1,528 条断言通过；`runIsolatedWorld -PacceptMinecraftEula` 通过，包含 `ULTRAMARINE_RUNTIME_PASS: 39` 和 `ULTRAMARINE_WORLD_PASS: RESTART 12`。
- 1.21.2、1.21.3、1.21.4 强制 `compileJava --rerun-tasks` 通过。1.21.5 `regressionTest` 通过 1,555 条断言；1.21.6 `runIsolatedWorld -PacceptMinecraftEula` 通过，包含 `ULTRAMARINE_RUNTIME_PASS: 45` 和 `ULTRAMARINE_WORLD_PASS: RESTART 139`；1.21.8 `regressionTest` 通过 1,527 条断言。
- 1.21.9 和 1.21.10 强制编译、完整 `build` 通过，回归各 1,474 条断言；1.21.11 完整 `build` 通过，回归 1,474 条断言。
- 26.3 `regressionTest` 通过 1,518 条断言；`runRuntimeTest` 通过 100 条生产断言，其中包含窑炉菜单注册命名空间、木工台过期输出数量、食物效果配置及香炉持久化边界检查。
- root `regressionTest`、1.20.5 full `build`、1.21.5/1.21.8 `regressionTest`、1.21.9/1.21.10/1.21.11 full `build`、26.3 full `build` 均通过。26.1/26.2 `compileJava` 通过；1.20.2–1.20.4、1.20.6、1.21–1.21.4 `compileJava` 通过。Python 工具单测 23 项通过。全部 24 个 Minecraft 目标的完整构建矩阵未在本次补充验证中重跑。真实 datapack 热重载客户端操作、多人菜单竞态以及全部目标的客户端交互仍未覆盖。

## 2026-12-03 渲染与装饰楼梯修复回归（0.7.0.1fixed历史证据）

24个精确Minecraft目标的完整build与regressionTest均已重跑通过；每个目标新增16,674条实际注册方块行为断言，总回归数量为18,148–18,229。三色孔明灯与木工台保留下方石面，6种装饰楼梯支持内外角；两种正脊楼梯保持原样。资源测试5项、22树JSON/引用检查、24目标主包和源码包归档检查全部通过。另对1.20.1、1.21.2、26.3各执行96例缺shape旧方块状态读取检查。

本轮未启动客户端或世界，未重跑历史Fabric/世界记录。逐目标断言数量、放置测试边界、旧存档邻居更新说明、成品目录和日志见 [RENDERING_FIX_REPORT.md](RENDERING_FIX_REPORT.md)。

## 2026-12-03 版本号统一为0.7.0.2fixed

本次24个精确目标统一使用 `0.7.0.2fixed`，全部重新执行完整build与regressionTest并以退出码0完成，每目标方法断言为18,148–18,229条。28项Python资源与工具测试通过。全部主包内 `fabric.mod.json` 的实际版本为 `0.7.0.2fixed`，Minecraft依赖与精确目标一致。以上 `0.7.0.1fixed` 记录保留其历史执行范围；本轮未启动客户端或世界，未重跑历史Fabric/世界测试。

`python scripts/validate-matrix.py --collect release/verified-0.7.0.2fixed` 退出码为0；24个主包、24个源码包均通过归档检查，共48个JAR及 `SHA256SUMS.txt` 已收集到该目录。机器可读大小与哈希索引见 `versions/release-artifacts.json`，构建日志位于 `build/version-0.7.0.2fixed-validation/`。此前的 `release/verified-0.7.0.1fixed/` 和 `build/rendering-fix-artifacts/` 保留为历史产物。
