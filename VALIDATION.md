# 0.7.0.1fixed 验证记录

记录日期：2026-11-29，Asia/Shanghai。本次目标为 24 个精确 Minecraft 正式版本的 Fabric 移植。两份审核报告逐项复核见 [AUDIT_RESOLUTION.md](AUDIT_RESOLUTION.md)。逐版状态见 [VERSION_SUPPORT.md](VERSION_SUPPORT.md)。

## 已执行的检查

- 根 1.20.1 和独立 1.20 工程完整构建通过；各 1,522 条直接调用生产方法的断言通过。隔离 Fabric 运行各 23 条断言通过。最新真实菜单点击、配方、窑炉和葫芦隔离世界检查为 CREATE 19 / RESTART 16 条通过。
- 1.20.2–1.20.6 完整构建、每版 1,522 条生产方法断言、38 条 Fabric 加载断言和隔离世界 RESTART 12 通过。1.21、1.21.1 每版通过 1,522 条方法断言、38 条 Fabric 断言和 RESTART 35。
- 1.21.2–1.21.4 每版通过 1,522 条方法断言、38 条 Fabric 断言和 RESTART 142，真实检查六个职业的普通/实验交易表及游商普通/实验特殊物品池。1.21.5 每版通过 1,522 条方法断言、38 条 Fabric 断言和 RESTART 136；1.21.6–1.21.8 为 1,522、40、136。后四版的目标 API 不公开实验游商池字段/注册接口；普通特殊物品池与职业实验交易均有实际断言。
- 1.21.9–1.21.11 每版通过 1,474 条生产变换断言和 120 条真实 Fabric 世界断言，包括职业及游商实验交易、重复服务启动、配方加载和存档重启。
- 26.1、26.1.1、26.1.2、26.2、26.3 每版实际独立构建，1,474 条变换方法断言和最终每版 90 条真实 Fabric 世界断言通过。早期 74/81 是历史验证数量，已由90条最终套件取代。
- 根资源检查：5,946 份 JSON、33,237 处内部模型/材质引用和 40 个递归嵌套依赖检查通过。脚本黑盒回归 23 项通过，包含 PowerShell 5.1 / 7、预演、失败传播及复制一致性。
- 24 个目标的主包和 sources 全部通过 ZIP CRC、重复及大小写冲突、入口和 Mixin 类、正式 AW namespace、精确 Minecraft 和模组版本、许可证和第三方声明检查。测试模组与测试资源不进入正式产物。48 个文件已收集到 `release/verified-0.7.0.1fixed/`，SHA-256 与大小清单见 `versions/release-artifacts.json` 和该目录下的 `SHA256SUMS.txt`。执行 `python scripts/validate-matrix.py` 可重现完整检查；存在未构建目标时命令会失败。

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
