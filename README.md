# Ultramarine: Recast

Ultramarine 的非官方 Fabric 移植，提供中式建筑、家具、装饰、食物和加工工站。上游项目为 [LocusAzzurro/Ultramarine](https://github.com/LocusAzzurro/Ultramarine)，移植仓库为 [SC-Sunflower/Ultramarine-recast](https://github.com/SC-Sunflower/Ultramarine-recast)。作者与贡献者见 [CREDITS.md](CREDITS.md)。

当前修复版本：**0.7.0.1fixed**，目标为 **Minecraft 1.20.1 / Fabric**。本分支不声明 Minecraft 1.20、Forge、NeoForge 或其他版本兼容性。已有注册 ID 保持兼容；升级存档前应保留备份。

## 安装

- Minecraft **1.20.1**，Fabric Loader **0.15.7 或更高**。
- Fabric API **0.92.12+1.20.1 或兼容的更新版本**。
- Java **17 或更高**用于运行 Minecraft；构建使用 JDK **21**，产物目标字节码为 Java 17。
- Porting Lib 2.3.8+1.20.1 已随产物嵌入。JEI、REI、Jade 均为可选集成。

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

游戏回归步骤与未验证范围见 [TESTING.md](TESTING.md)，逐项修复见 [FIX_LOG.md](FIX_LOG.md)，工作过程见 [WORK_LOG.md](WORK_LOG.md)。

## 打包与维护

```powershell
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1 -DryRun
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1
```

`publish.ps1` 仅校验并复制当前目标版本产物到 `release/`，不上传仓库。实例部署须通过独立命令指定路径，默认预演；细节见 [scripts/README.md](scripts/README.md)。

保留 `src/`、Gradle Wrapper、配置、脚本、许可证与文档；不要提交 `.gradle/`、`build/`、`libs/`、`run/`、`release/`、缓存或存档。版本与依赖统一由 `gradle.properties` 管理。

## 许可证

代码许可证见 [LICENSE](LICENSE)，上游版权与资源许可原文见 [LICENSE-UPSTREAM](LICENSE-UPSTREAM)。上游代码为 BSD-3-Clause，模型、纹理、音频及其他艺术/文字资源按 CC BY-NC 4.0 授权。再分发应保留作者、版权和许可证，资源的非商业限制仍适用。
