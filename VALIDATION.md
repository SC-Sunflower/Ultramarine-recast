# 交付验证报告

日期：2026-11-28，Asia/Shanghai。版本：0.7.0.1fixed，Minecraft 1.20.1 / Fabric。基准：`68bf819223828bb01b2cf53071a65e8fc345eb69`。

## 已执行且通过

| 检查 | 结果与范围 |
|---|---|
| 依赖准备 | 标准fetch脚本根据properties查询Modrinth发行版，SHA-512校验成功，提取39模块 |
| 完整构建 | JDK21、Gradle9.4.1，`build --offline --no-daemon --no-build-cache --rerun-tasks`；11任务实际执行成功，无外部init依赖注入 |
| 生产方法回归 | 546条断言通过；实际调用长桌/装饰块变换、半高碰撞、考古REPLACE；独立JVM，不启动世界 |
| 工具黑盒回归 | 5项通过：Windows替换与幂等、publish预演无写入、失败/错误目标传播、当前二进制原样打包、隔离部署Loader过滤与备份 |
| PowerShell语法 | 6份ps1 AST解析无错误 |
| Python语法 | 仓库py均可解析，工具回归使用标准库 |
| 资源 | 5946份JSON可解析，33237处内部模型/材质引用存在，雕花模板与PlayerMixin已登记 |
| JAR | id/version/精确MC版本、两份根许可证、ZIP CRC与40个递归嵌套依赖检查通过；测试类未混入生产包 |
| 发布脚本 | 本地产物复制和SHA-256一致，无JAR二次改写；未操作真实实例 |

原始构建/验证证据保存在本次独立审计目录的`validation/fixed-final-build.log`、`fixed-regression.log`、`fixed-tools-tests.log`；源码保留可重复执行的任务和脚本。

## 环境情况

项目Wrapper下载Gradle分发包曾遇网络超时，本次实际构建使用本机缓存的相同版本Gradle9.4.1。源码Wrapper仍指向官方HTTPS分发地址，超时由10秒增加到60秒；未对“首次下载在任何网络均成功”作承诺。

构建仍有原有deprecated/unchecked警告与Loom插件的Gradle10兼容性提示。当前固定Gradle9.4.1构建成功，未进行无关全量依赖升级或变量格式重写。

## 未执行与残余限制

- 未启动Minecraft客户端/专用服务器，未实际验证Mixin加载、REI布局、音效和剪刀挖掘行为。
- 未执行真实存档卸载/重载、多玩家交互、保护插件兼容以及TPS/内存profiling。A03持久化修复有源码调用链依据，但未宣称游戏刷物复现与复测。
- 窑炉缓存适用于当前固定结果的CompositeSmeltingRecipe；若未来改为输入NBT决定产物，需将产物缓存键扩展为输入身份。
- Player.getDestroySpeed没有目标位置参数，事件位置仍为玩家所在方块；当前剪刀回调不使用该参数。未来位置敏感回调应改用合适的破坏入口。
- 交易表一次性合并适用于当前静态注册模型；其他模组若每次开服重建整张表，需要按其生命周期适配。
- 考古仅处理内置单池表，尊重数据包覆盖，不强行修改自定义多池分布。
- GitHub Actions配置已添加，尚未提交到远端触发。没有推送、Release发布或真实游戏部署。

所有A01–A29均已有对应代码修复与验证记录，详见`FIX_LOG.md`。这不等同于证明软件无任何未知缺陷；真实游戏回归清单见`TESTING.md`。
