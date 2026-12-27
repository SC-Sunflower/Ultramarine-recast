# Ultramarine: Recast

**非官方 Fabric 移植。** 已获上游作者授权，遵循上游许可协议发布。

本仓库是 [LocusAzzurro/Ultramarine](https://github.com/LocusAzzurro/Ultramarine) 0.7 的社区 Fabric 移植，与上游项目无隶属关系。

## 安装与反馈

在 [Releases](https://github.com/SC-Sunflower/Ultramarine-recast/releases) 选择与 Minecraft 版本一致的 Fabric 模组 JAR，放入对应实例的 `mods` 目录，并安装匹配的 Fabric Loader 和 Fabric API。`-sources.jar` 仅供查阅源码。

遇到移植版问题，请在 [Ultramarine: Recast Issues](https://github.com/SC-Sunflower/Ultramarine-recast/issues) 提交复现步骤，并注明 Minecraft、Fabric Loader、Fabric API 和模组版本。

## 仓库结构

| 目录 | 内容 |
|---|---|
| `src/` | 上游 NeoForge 0.7 源码，作为移植对照基线保留，未修改 |
| `versions/` | 28 个独立的 Fabric 目标工程，每个都是完整可构建的 Gradle 项目 |

`versions/` 下的目标是并列关系，互不共享构建产物。

## 目标版本

- Minecraft 1.18.2、1.19.2
- Minecraft 1.20 – 1.20.6
- Minecraft 1.21 – 1.21.11
- Minecraft 26.1 – 26.4.1

## 语言

所有目标版本均提供英语（`en_us`）、简体中文（`zh_cn`）、繁体中文（台湾，`zh_tw`）、日语（`ja_jp`）、韩语（`ko_kr`）、德语（`de_de`）、西班牙语（`es_es`）、巴西葡萄牙语（`pt_br`）、俄语（`ru_ru`）、意大利语（`it_it`）、瑞典语（`sv_se`）、阿拉伯语（`ar_sa`）和法语（`fr_fr`）。模组语言文件及 Patchouli 手册资源按目标版本分别打包。

1.18.2 和 1.19.2 使用双槽锻造台。先在工作台制作青花瓷升级锻造模板，再用金质工具和模板完成升级。两个版本都用白桦木和竹子制作樱花木构件和竹席。1.18.2 中的红树木构件改用金合欢木制作。

## 构建

从仓库根目录进入对应的 Fabric 工程构建。1.18.2 至 1.21.11 使用 JDK 21，26.x 使用 JDK 25。输出字节码按目标版本分别兼容 Java 17、21 或 25。

以下示例构建 1.20.1。仅该版本需在首次构建前运行 `fetch-porting-lib.ps1`，脚本会下载并校验锁定的 Porting Lib，将编译所需的模块解压到本工程的 `libs/porting-lib/`。

```powershell
Set-Location -LiteralPath versions/1.20.1
.\scripts\fetch-porting-lib.ps1
.\gradlew.bat build --no-daemon --console=plain
```

产物位于当前工程的 `build/libs/`。在仓库根目录运行 `python -m unittest discover -s tests -v` 可检查跨版本配方与资源。

## 许可

- 上游代码：**BSD-3-Clause**
- 美术、模型、音效、手册等素材：**CC BY-NC 4.0**（禁止商业使用）

原始版权与许可文本见各版本目录下的 `LICENSE`、`LICENSE-UPSTREAM`、`NOTICE.md`、`THIRD_PARTY_NOTICES.md`、`CREDITS.md`。

本仓库不包含 Minecraft 游戏文件，也不分发 Mojang 的资源或映射。
