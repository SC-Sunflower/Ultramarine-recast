# 精确版本支持与验证状态

版本：**0.7.0.2fixed**，Fabric。记录日期：2026-12-03，Asia/Shanghai。以下24个目标来自维护者当前请求。每个目标独立编译和验证；26.1的两个补丁通过同工程的精确 Minecraft 属性分别构建。

本次24个 `0.7.0.2fixed` 目标已全部重跑完整build与regressionTest并通过，主包版本和Minecraft精确依赖均已核对，48个归档及28项Python资源与工具测试通过。下表的build和方法断言为当前版本证据；Fabric、世界及客户端记录保留其历史验证范围，本轮未重跑。最新修复、产物与验证状态见 [RENDERING_FIX_REPORT.md](RENDERING_FIX_REPORT.md)。

本表的PASS表示已列出的自动检查范围；客户端呈现、双人竞争、可选集成组合及正式旧存档迁移须另有记录。仍在迁移的目标不能上架为受支持版本。主包仅对精确Minecraft版本声明依赖，不能改名后用于另一目标。

| Minecraft | 源工程 | 运行Java | 当前0.7.0.2fixed构建证据及历史运行记录 |
| --- | --- | --- | --- |
| 1.20 | `versions/1.20` | 17 | build PASS；方法18196；Fabric23；世界CREATE19/RESTART16 |
| 1.20.1 | `.` | 17 | build PASS；方法18196；Fabric23；世界CREATE19/RESTART16 |
| 1.20.2 | `versions/1.20.2` | 17 | build PASS；方法18196；Fabric38；隔离世界RESTART12 |
| 1.20.3 | `versions/1.20.3` | 17 | build PASS；方法18196；Fabric38；隔离世界RESTART12 |
| 1.20.4 | `versions/1.20.4` | 17 | build PASS；方法18196；Fabric38；隔离世界RESTART12 |
| 1.20.5 | `versions/1.20.5` | 21 | build PASS；方法18202；Fabric38；隔离世界RESTART12 |
| 1.20.6 | `versions/1.20.6` | 21 | build PASS；方法18196；Fabric38；隔离世界RESTART12 |
| 1.21 | `versions/1.21` | 21 | build PASS；方法18196；Fabric38；隔离世界RESTART35 |
| 1.21.1 | `versions/1.21.1` | 21 | build PASS；方法18196；Fabric38；隔离世界RESTART35 |
| 1.21.2 | `versions/1.21.2` | 21 | build PASS；方法18196；Fabric38；双表交易/重启RESTART142 |
| 1.21.3 | `versions/1.21.3` | 21 | build PASS；方法18196；Fabric38；双表交易/重启RESTART142 |
| 1.21.4 | `versions/1.21.4` | 21 | build PASS；方法18196；Fabric38；双表交易/重启RESTART142 |
| 1.21.5 | `versions/1.21.5` | 21 | build PASS；方法18229；Fabric38；双表交易/重启RESTART136 |
| 1.21.6 | `versions/1.21.6` | 21 | build PASS；方法18196；Fabric40；双表交易/重启RESTART136 |
| 1.21.7 | `versions/1.21.7` | 21 | build PASS；方法18196；Fabric40；双表交易/重启RESTART136 |
| 1.21.8 | `versions/1.21.8` | 21 | build PASS；方法18201；Fabric40；双表交易/重启RESTART136 |
| 1.21.9 | `versions/1.21.9` | 21 | build PASS；方法18148；Fabric隔离世界120；实验职业及游商池检查 |
| 1.21.10 | `versions/1.21.10` | 21 | build PASS；方法18148；Fabric隔离世界120；实验职业及游商池检查 |
| 1.21.11 | `versions/1.21.11` | 21 | build PASS；方法18148；Fabric隔离世界120；实验职业及游商池检查 |
| 26.1 | `versions/26.1` | 25 | build PASS；方法18148；Fabric 隔离世界90 |
| 26.1.1 | `versions/26.1` | 25 | build PASS；方法18148；Fabric 隔离世界90 |
| 26.1.2 | `versions/26.1` | 25 | build PASS；方法18148；Fabric 隔离世界90 |
| 26.2 | `versions/26.2` | 25 | build PASS；方法18148；Fabric 隔离世界90 |
| 26.3 | `versions/26.3` | 25 | build PASS；方法18192；隔离服务器100；真实客户端进入主菜单、未见缺失纹理警告 |

1.21.2–1.21.4 的服务器检查覆盖普通/实验村民交易，以及游商普通档和实验特殊物品池。1.21.5–1.21.8 的目标映射 API 不提供实验游商表字段或对应注册接口；这些版本验证普通游商特殊物品池一次注册，并验证职业普通/实验交易表。

机器可读构建矩阵：[versions/targets.json](versions/targets.json)。最终安装包和sources检查使用 `python scripts/validate-matrix.py`，任何目标缺包、元数据错误或许可缺失均以失败结束。仅全部选中目标成功后才用 `--collect release/verified-0.7.0.2fixed` 收集。开发和 runtime-checks 包不能安装或发布为正式主包。

本轮24目标的48个已校验JAR位于 `release/verified-0.7.0.2fixed/`，SHA-256清单为该目录的 `SHA256SUMS.txt`；机器可读大小与哈希索引见 [versions/release-artifacts.json](versions/release-artifacts.json)，日志位于 `build/version-0.7.0.2fixed-validation/`。此前的 `build/rendering-fix-artifacts/` 和 `release/verified-0.7.0.1fixed/` 保留为历史产物，不能改名后作为新版安装包。

根1.20.1需Fabric API 0.92.12+1.20.1，并内嵌原样Porting Lib2.3.8+1.20.1。其它目标的精确构建依赖以该工程gradle.properties和最终发布清单为准。构建Java为旧目标21、26.x为25；Java17运行目标的字节码release仍为17。

验证方法、残余日志及不覆盖的场景见 [VALIDATION.md](VALIDATION.md) 和 [TESTING.md](TESTING.md)。工作流通过与否以真实GitHub Actions记录为准。许可证和上架门槛见 [NOTICE.md](NOTICE.md) 与 [RELEASE.md](RELEASE.md)。
