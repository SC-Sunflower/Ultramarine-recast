# Third-party notices

The Fabric runtime has required external dependencies and an embedded Porting Lib aggregate JAR. This project keeps Porting Lib's 39 modules as separate nested JARs and does not shade or modify them.

| Component | Version | Role | License and source |
| --- | --- | --- | --- |
| Porting Lib | 2.3.8+1.20.1 | Embedded Fabric nested dependency | LGPL-2.1-or-later; exact notice in `licenses/PORTING-LIB-LICENSE.txt`; sources/revision recorded by upstream Porting Lib |
| Fabric Loader | 0.16.14 | Required external loader | Fabric project license and source |
| Fabric API | 0.91.1+1.20.1 | Required external API | Fabric project license and source |
| REI API | 12.1.785 | Compile-only optional integration | REI project license and source; not embedded |
| Jade | 11.13.3+fabric | Compile-only optional integration | Jade project license and source; not embedded |
| Night Config | 3.6.6 | Porting Lib nested dependency | LGPL-3.0; notice in `licenses/NIGHT-CONFIG-LICENSE.txt` |
| Reach Entity Attributes | 2.4.0 | Porting Lib nested dependency | MIT; notice in `licenses/REACH-ENTITY-ATTRIBUTES-LICENSE.txt` |
| MixinExtras Fabric | 0.4.1 | Embedded runtime library | MIT license in the nested JAR |
| MixinExtras | 0.4.0-beta.2 | Porting Lib nested dependency | MIT; notice in `licenses/MIXINEXTRAS-LICENSE.txt` |

The full upstream Porting Lib notice and other bundled-license texts are retained in `licenses/`. The lock file `scripts/release-dependencies.json` records the exact Porting Lib aggregate filename, release source, and SHA-512. The dependency-preparation script extracts only its nested compile modules into the ignored `libs/porting-lib/` directory.

For binary distribution, include the corresponding third-party source archives and notices. The 1.20.1 release materials provide the archives listed in `licenses/third-party-sources.json` separately from the mod and its sources JAR. The list includes the original download URLs, file sizes and SHA-256 checksums.
