# Third-party notices

The release JAR does not embed Fabric Loader, Fabric API, Minecraft game files, Mojang mappings, REI, Jade, or Porting Lib.

Required external runtime dependencies are Fabric Loader `0.20.1` and Fabric API `0.106.1+1.21.2`. Optional compile-only integrations are REI API `17.0.807` and Jade `16.0.0+fabric`. Modrinth classifies the Jade build for Minecraft 1.21.2 as beta. These integrations are suggested by `fabric.mod.json`, not required dependencies, and are not bundled.

MixinExtras Fabric 0.4.1 is embedded in the release JAR under its MIT license.

Minecraft and Mojang mapping artifacts are obtained through the build tool and are not redistributed by this project. Review the current terms for every external dependency before distributing binaries. Upstream source and creative asset terms remain separate as described in `LICENSE-UPSTREAM`.
