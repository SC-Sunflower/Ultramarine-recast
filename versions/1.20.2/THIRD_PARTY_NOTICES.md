# Third-party notices

This notice describes dependencies used by the Minecraft 1.20.2 Fabric target. The release JAR includes only the project's notices and license files that apply to the published project and its embedded MixinExtras library.

| Component | Version | Role | License and source |
| --- | --- | --- | --- |
| Fabric Loader | 0.16.14 | Required external loader | Fabric project license and source |
| Fabric API | 0.91.6+1.20.2 | Required external runtime API | Fabric project license and source |
| REI API | 13.0.655 | Optional compile-only integration | REI project license and source; not embedded |
| Jade | 12.3.0 | Optional compile-only integration | Jade project license and source; not embedded |
| MixinExtras Fabric | 0.4.1 | Embedded runtime library | MIT; license in `licenses/MIXINEXTRAS-LICENSE.txt` |

Porting Lib is not a runtime or release dependency of this target. The retained `scripts/fetch-porting-lib.ps1`, `scripts/release-dependencies.json`, and Porting Lib, Night Config, and Reach Entity Attributes license files are inherited inactive tooling and records. They are retained in the source tree for historical context and are excluded from release and sources JARs. They do not describe the dependencies of the 1.20.2 build.

The upstream Ultramarine source and asset licenses remain in `LICENSE-UPSTREAM`, and the project notices and credits remain in the release artifact. Obtain any additional source archives required by the license terms of dependencies before distributing a release.
