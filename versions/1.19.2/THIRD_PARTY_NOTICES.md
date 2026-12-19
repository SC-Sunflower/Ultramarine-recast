# Third-party notices

This notice describes dependencies used by the Minecraft 1.19.2 Fabric target. The release JAR includes project notices and the license file for its embedded MixinExtras library.

| Component | Version | Role | License and source |
| --- | --- | --- | --- |
| Fabric Loader | 0.16.14 | Required external loader | Fabric project license and source |
| Fabric API | 0.77.0+1.19.2 | Required external runtime API | Fabric project license and source |
| REI API | 9.2.784 | Optional compile-only integration | REI project license and source; not embedded |
| Jade | 8.7.3 | Optional compile-only integration | Jade project license and source; not embedded |
| JSR-305 annotations | 3.0.2 | Compile-only annotations | Maven artifact metadata identifies Apache-2.0; not embedded |
| MixinExtras Fabric | 0.4.1 | Embedded runtime library | MIT; license in `licenses/MIXINEXTRAS-LICENSE.txt` |

Porting Lib is not used by this target. The upstream Ultramarine source and asset licenses remain in `LICENSE-UPSTREAM`, and the project notices and credits remain in the release artifact. Obtain any additional source archives required by the license terms of dependencies before distributing a release.
