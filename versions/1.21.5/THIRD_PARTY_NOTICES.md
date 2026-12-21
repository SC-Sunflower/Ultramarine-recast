# Third-party notices

The published mod JAR does not bundle Fabric Loader, Fabric API, REI, Jade, or other optional client integrations. These remain external runtime or compile-only dependencies and retain their own licensing terms.

Fabric Loader 0.20.1 and Fabric API 0.128.2+1.21.5 are required external runtime dependencies. REI API 19.0.809+fabric is a stable optional compile-only client integration. Jade 18.2.0+fabric is a beta optional compile-only client integration for Minecraft 1.21.5. Neither is embedded in the release JAR. Their API source classes are present only in Gradle's development cache. Minecraft game files and Mojang mappings are not distributed by this repository.

MixinExtras Fabric 0.4.1 is embedded in the release JAR under its MIT license.

Before distributing any binary, review the current license terms for every external dependency and include any required source materials. The upstream code and creative assets keep separate licenses as described in `LICENSE-UPSTREAM`.
