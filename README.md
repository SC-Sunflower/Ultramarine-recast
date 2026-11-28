# Ultramarine: Recast

Ultramarine 的非官方 Fabric 移植，提供中式建筑、家具、装饰、食物和加工工站。上游项目为 [LocusAzzurro/Ultramarine](https://github.com/LocusAzzurro/Ultramarine)，移植仓库为 [SC-Sunflower/Ultramarine-recast](https://github.com/SC-Sunflower/Ultramarine-recast)。作者与贡献者见 [CREDITS.md](CREDITS.md)。

当前修复版本：**0.7.0.1fixed**。本仓库包含 Minecraft **1.20 全系列、1.21 全系列、26.1 全系列、26.2 和 26.3** 共 24 个 Fabric 目标；各目标的实际验证状态见 [VERSION_SUPPORT.md](VERSION_SUPPORT.md)。根工程对应 1.20.1，其余源码位于 `versions/`；其中 26.1、26.1.1、26.1.2 三个目标共用 `versions/26.1` 工程，通过精确的 Minecraft 属性分别构建。每个安装包只支持文件名与元数据中标注的精确 Minecraft 版本。已有注册 ID 保留；升级存档前应备份。

## 安装（以根工程 1.20.1 为例）

- Minecraft **1.20.1**，Fabric Loader **0.15.7 或更高**。
- Fabric API **0.92.12+1.20.1 或兼容的更新版本**。
- Java **17 或更高**用于运行 Minecraft；构建使用 JDK **21**，产物目标字节码为 Java 17。
- Porting Lib 2.3.8+1.20.1 已原样嵌入。REI、Jade 和 Patchouli 为可选集成；JEI 仅可共存，本项目没有实现其自定义工站配方插件。

把 `ultramarine-recast-fabric-1.20.1-0.7.0.1fixed.jar` 放入实例的 `mods/`，并安装 Fabric API。专用服务器与客户端应使用相同模组版本。源码 ZIP 和 `-sources.jar` 用于开发，不是安装包。

## 从源码构建

需要可联网的 JDK 21，以及 PowerShell 5.1+ 或 PowerShell 7。首次构建会下载 Gradle、Minecraft 映射及依赖。在仓库根目录运行：

```powershell
powershell -ExecutionPolicy Bypass -File scripts/fetch-porting-lib.ps1
.\gradlew.bat build --no-daemon --console=plain
```

在 Linux/macOS 上可使用 PowerShell 7 运行依赖准备脚本，然后执行 `bash ./gradlew build`。脚本从 `gradle.properties` 读取 Porting Lib 版本，通过 Modrinth 查询精确发行版并校验 SHA-512，提取编译所需的 39 个嵌套模块到被 Git 忽略的 `libs/porting-lib/`。不能跳过该步骤。正式 JAR 由 Gradle 自己生成，无需修改依赖声明或二次打包。

输出位于 `build/libs/`：

```text
ultramarine-recast-fabric-1.20.1-0.7.0.1fixed.jar
ultramarine-recast-fabric-1.20.1-0.7.0.1fixed-sources.jar
```

## 验证

`build` 包含 `regressionTest`，直接调用生产代码检查长桌旋转/镜像、装饰块镜像、半高碰撞和考古权重。另有不依赖 Minecraft 启动的脚本/资源检查：

```powershell
.\gradlew.bat regressionTest --no-daemon
python scripts/validate-source.py --jar build/libs/ultramarine-recast-fabric-1.20.1-0.7.0.1fixed.jar
python -m unittest discover -s tests -v
```

Python 检查只使用标准库。脚本回归在临时目录验证 Windows JAR 替换、预演无写入和发布失败传播，不访问真实游戏实例。GitHub Actions 配置见 [build.yml](.github/workflows/build.yml)，本地通过不代表远端工作流已经运行。

**构建结果与发布状态：** 根工程和独立 1.20 各通过 1,522 条生产方法断言、23 条 Fabric 加载断言，以及真实菜单点击、配方、窑炉和葫芦隔离世界 CREATE 19 / RESTART 16 条检查。现代五个 26.x 目标各通过 1,474 条方法断言和每版 90 条 Fabric 隔离世界断言。它们不能代替全部客户端、多人或旧存档回归。逐版结果见 [VERSION_SUPPORT.md](VERSION_SUPPORT.md)，不能用根工程结果代替其他版本。

24 个精确目标的主包与 sources 已全部通过 ZIP、元数据、入口类、Mixin、Access Widener、许可证和第三方声明校验。48 个归档及其 SHA-256 位于 `release/verified-0.7.0.1fixed/`，机器可读清单在 [release-artifacts.json](versions/release-artifacts.json)。这份本地产物集不代表远端 CI 或平台审核已通过。

游戏回归步骤与未验证范围见 [TESTING.md](TESTING.md)，已知限制见 [KNOWN_ISSUES.md](KNOWN_ISSUES.md)，逐版支持状态见 [VERSION_SUPPORT.md](VERSION_SUPPORT.md)。

## 打包与维护

```powershell
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1 -DryRun
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1
```

`publish.ps1` 仅校验并复制当前目标版本产物到 `release/`，不上传仓库。实例部署须通过独立命令指定路径，默认预演；细节见 [scripts/README.md](scripts/README.md)。

保留 `src/`、Gradle Wrapper、配置、脚本、许可证与文档；不要提交 `.gradle/`、`build/`、`libs/`、`run/`、`release/`、缓存或存档。版本与依赖统一由 `gradle.properties` 管理。

## 许可证

代码许可证见 [LICENSE](LICENSE)，上游版权与资源许可原文见 [LICENSE-UPSTREAM](LICENSE-UPSTREAM)。上游代码为 BSD-3-Clause，模型、纹理、音频及其他艺术/文字资源按 CC BY-NC 4.0 授权。再分发应保留作者、版权和许可证，资源的非商业限制仍适用。

## 贡献

向本仓库提交贡献，即表示你同意将所贡献代码的权利授予本项目的版权持有者，供本项目使用与再分发。若不同意该条款，请不要提交贡献。我们会以适当方式致谢，例如在 [CREDITS.md](CREDITS.md) 中列入你的名字。此项沿用上游项目的贡献条款。


## 版本命名

本轮按维护者要求精确使用 `0.7.0.1fixed`。Fabric Loader 可以加载该版本字符串，但它不符合扩展 SemVer，会输出版本格式警告；请勿对它使用常规版本范围排序，也不要把旧的 `0.7.0.1` 或 `0.7.0.1fixed` 包改名后充当本版本。每个正式支持目标必须有独立的构建配置和验证记录。

## 分发与上架

本仓库代码、资源和嵌套依赖分别使用不同许可证，参见 [NOTICE.md](NOTICE.md) 和 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。资源 CC BY-NC 4.0 的非商业条件适用于再分发。[GitHub 条款](https://docs.github.com/en/site-policy/github-terms/github-terms-of-service)对上传者内容的定义明确排除他人创作的底层内容；本 fork 保留上游署名与许可，不代表上游授予额外权利。Modrinth、CurseForge 等平台上架前仍须核对其分发条款。未取得覆盖商业使用的授权前保持项目奖励、广告收益分成、付费下载及付费再分发关闭。关闭奖励不等同于平台已批准上架。

维护者声明已获得原作者口头授权，条件是遵循公开许可；未公开书面凭据，因此合规依据仍以上游公开许可为准。平台资料及发布门槛见 [RELEASE.md](RELEASE.md)。
