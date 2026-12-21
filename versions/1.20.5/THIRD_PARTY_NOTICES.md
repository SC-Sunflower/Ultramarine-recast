# Third-party notices

This Minecraft 1.20.5 project does not embed Porting Lib, Fabric Loader, Fabric API, REI, Jade, or other optional client mods in its release JAR.

| Component | Version | Role |
|---|---|---|
| Fabric Loader | 0.16.14 | Required external loader |
| Fabric API | 0.97.1+1.20.5 | Required external runtime API |
| REI API | 15.0.787 | Compile-only optional integration |
| Jade | 14.1.0+fabric | Compile-only optional integration |
| MixinExtras Fabric | 0.4.1 | Embedded runtime library under the MIT license |
| JSR-305 annotations | 3.0.2 | Compile-only annotations |

The project-local storage adapters were carried forward from the earlier Fabric adaptation and updated for Minecraft 1.20.5 components and registry-aware serialization. Original source comments and relevant historical third-party license texts in `licenses/` are retained. Those files and `licenses/third-party-sources.json` record provenance; they do not mean that the older 1.20.1 Porting Lib binary or its nested dependencies are included in this version. There is no Porting Lib dependency-preparation step for this project.

External dependencies retain their own licenses and source-distribution terms. Minecraft game files and Mojang mappings are not distributed by this repository. Upstream Ultramarine code and assets keep the separate licenses described in `LICENSE-UPSTREAM`. Preserve the applicable copyright and license notices when redistributing code or creative assets.
