# 已知限制 — 0.7.0.2fixed

- Fabric 接受维护者指定的版本串 `0.7.0.2fixed`，但它不符合扩展 SemVer，会有格式警告；不要使用语义版本范围对它排序。
- 根1.20.1包含原样Porting Lib2.3.8，专用服务器会有该依赖的客户端Mixin target缺失和空global_loot_modifier_serializers registry日志；当前隔离世界通过创建与保存重启。未重写第三方兼容元数据或伪造零警告。
- seat和travelling_merchant没有专用DataFixer，日志会提示。跨游戏版本世界升级必须备份；没有证明所有旧正式存档可无损迁移，更不支持将高版本世界降级。
- 真实1.20.1客户端已检查创造页、模型、木工台配方和单人专用服务器连接。每个目标的客户端渲染、多人同步、经验竞争领取、可选REI/Jade/Patchouli组合、保护插件仍需按TESTING.md覆盖，不能由自动方法/世界断言代替。
- 尚无相同地图和模组组合的TPS/内存profiling，不提供性能提升百分比。
- 部分适配仍使用固定版本下可用的弃用API，Loom仍提示Gradle10兼容性；固定Gradle9.4.1，后续升级需重新验收。
- 代码BSD-3-Clause、资源CC BY-NC4.0和第三方LGPL/MIT各自生效。没有额外商业授权的证据；平台审核、收益及必要分发授权要独立核对。平台批准状态以实际记录为准。

本页客户端与世界记录沿用旧版本历史证据；`0.7.0.2fixed` 已通过24目标完整构建、方法回归及归档校验，本轮未重跑客户端或世界。逐版事实以VERSION_SUPPORT.md和VALIDATION.md为准。问题提交请附精确Minecraft/Fabric/API版本、模组版本、已脱敏日志和可复制步骤，不上传访问令牌或完整私人存档。
