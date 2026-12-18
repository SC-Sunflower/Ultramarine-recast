# Ultramarine: Recast

**非官方 Fabric 移植。** 已获上游作者授权，遵循上游许可协议发布。

本仓库是 [LocusAzzurro/Ultramarine](https://github.com/LocusAzzurro/Ultramarine) 0.7 的社区 Fabric 移植，与上游项目无隶属关系。

## 仓库结构

| 目录 | 内容 |
|---|---|
| `src/` | 上游 NeoForge 0.7 源码，作为移植对照基线保留，未修改 |
| `versions/` | 24 个独立的 Fabric 目标工程，每个都是完整可构建的 Gradle 项目 |

`versions/` 下的目标是并列关系，互不共享构建产物。

## 目标版本

- Minecraft 1.20 – 1.20.6
- Minecraft 1.21 – 1.21.11
- Minecraft 26.1 – 26.3

## 构建

每个目标独立构建。以 1.20.1 为例：

```powershell
cd versions/1.20.1
.\gradlew.bat build --no-daemon --console=plain
```

JDK 要求：1.20–1.21.11 使用 JDK 21 构建；26.x 使用 JDK 25。产物字节码级别按目标版本分别为 Java 17 或 21。

## 许可

- 上游代码：**BSD-3-Clause**
- 美术、模型、音效、手册等素材：**CC BY-NC 4.0**（禁止商业使用）

原始版权与许可文本见各版本目录下的 `LICENSE`、`LICENSE-UPSTREAM`、`NOTICE.md`、`THIRD_PARTY_NOTICES.md`、`CREDITS.md`。

本仓库不包含 Minecraft 游戏文件，也不分发 Mojang 的资源或映射。
