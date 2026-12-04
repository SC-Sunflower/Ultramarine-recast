# Third-party notices

This notice describes the dependencies used by the Minecraft 1.20.4 Fabric target. Only MixinExtras is included in the release JAR. REI and Jade remain optional compile-only integrations.

| Component | Version | Role | License and source |
| --- | --- | --- | --- |
| Fabric Loader | 0.20.1 | Required external loader | Fabric project license and source |
| Fabric API | 0.97.3+1.20.4 | Required external runtime API | Fabric project license and source |
| REI | 14.1.786+fabric | Optional compile-only integration | REI project license and source; not embedded |
| Jade | 13.3.1 | Optional compile-only integration | Jade project license and source; not embedded |
| MixinExtras Fabric | 0.4.1 | Included runtime library | MIT; license in `licenses/MIXINEXTRAS-LICENSE.txt` |

Porting Lib is not a runtime or release dependency. The inherited Porting Lib preparation script, dependency lock, test fixture, and unused license texts are not invoked by this target's build and are excluded from the release and sources JARs. The release JAR license allowlist contains only the MixinExtras license text.

The upstream Ultramarine source and asset licenses remain in `LICENSE-UPSTREAM`; project notices and credits remain in the release artifact. Obtain any additional source archives required by dependency license terms before distributing a release.
