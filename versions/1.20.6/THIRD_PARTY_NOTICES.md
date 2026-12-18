# Third-party notices

This Minecraft 1.20.6 project does not embed Fabric Loader, Fabric API, REI, Jade, or other optional client mods in its release JAR. MixinExtras Fabric is the only embedded library.

| Component | Version | Role |
|---|---|---|
| Fabric Loader | 0.20.1 | Required external loader |
| Fabric API | 0.100.8+1.20.6 | Required external runtime API |
| REI API | 15.0.787 | Compile-only optional integration |
| Jade | 14.2.4+fabric | Compile-only optional integration |
| MixinExtras Fabric | 0.4.1 | Embedded runtime library; MIT license included |
| JSR-305 annotations | 3.0.2 | Compile-only annotations |

The source tree retains relevant upstream copyright and license files. The release JAR includes the project's license and notice documents and only the MixinExtras license under `licenses/`. No Porting Lib library is used or embedded by this project.

External dependencies retain their own licenses and source-distribution terms. Minecraft game files and Mojang mappings are not distributed by this repository. Upstream Ultramarine code and assets keep the separate licenses described in `LICENSE-UPSTREAM`. Preserve the applicable copyright and license notices when redistributing code or creative assets.
