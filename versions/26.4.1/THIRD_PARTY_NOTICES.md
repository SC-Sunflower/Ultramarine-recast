# Third-party notices

The published mod JAR does not bundle Fabric Loader, Fabric API, REI, Jade, or other optional client integrations. These remain external runtime or compile-only dependencies and retain their own licensing terms.

Fabric Loader 0.20.1 and Fabric API 0.170.0+26.4.1 are required external runtime dependencies. REI 26.3.824+fabric and Jade 26.4.3+fabric are optional compile-only client integrations and are not embedded in the release JAR. REI is used as a compile-time API reference only. No REI runtime for Minecraft 26.4.1 was available during this port. Minecraft game files and Mojang mappings are not distributed by this repository.

MixinExtras Fabric 0.5.5 is embedded in the release JAR under its MIT license.

Before distributing any binary, review the current license terms for every external dependency and include any required source materials. The upstream code and creative assets keep separate licenses as described in `LICENSE-UPSTREAM`.
