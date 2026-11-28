# Minecraft 1.20.2 适配状态

模组版本：`0.7.0.1fixed`；平台：Fabric；依赖元数据只声明 Minecraft `1.20.2`。

主包和源码包构建成功；1,522 条生产方法断言、Fabric 加载后的 38 条生产断言、Java 17 隔离服务端运行，以及保存后重启的 12 条世界断言均通过。最终服务端日志：`versions/1.20.2-final-packaged-verified.log`。

已在 Fabric 加载运行中验证村民和流浪商人的交易表重复应用不增长。

产物通过精确 Minecraft 元数据、入口和 mixin 类、Access Widener、ZIP CRC、大小写冲突、测试类排除，以及根许可证、NOTICE 和第三方声明一致性检查。源码资源通过 JSON、内部模型/材质引用、模板标签和 PlayerMixin 接入检查。证据：`versions/1.20.2-final-source-verified.log`、`versions/1.20.2-final-matrix-verified.log`。主包与源码包大小及 SHA-256 记录于 `versions/legacy-artifacts.json`。

原注册 ID、存档字段和作者署名保留。已验证存储事务、容量/物品数量边界、配方和存档行为；1.20.5/6 保留 ItemStack.save 返回值，1.21.6 起验证空槽及损坏中间条目不会移动后续窑炉物品。Patchouli 创造模式标签指向实际注册 ID `ultramarine:tools_tab`。

尚未验证玩家客户端呈现、真实鼠标 GUI、多人同步、REI/Jade 联合安装、真实旧存档迁移和性能。服务端证据不代表这些场景已通过。没有提交、推送或平台发布；没有接触真实用户存档。
