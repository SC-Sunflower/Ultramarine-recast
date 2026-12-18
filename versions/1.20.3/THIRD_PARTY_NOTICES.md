# Third-party notices for Minecraft 1.20.3

The release JAR carries the project's notices and the license required for its embedded MixinExtras library.

| Dependency | Version | Use | Distribution and license |
|---|---:|---|---|
| Fabric Loader | 0.20.1 | Required runtime loader | External dependency |
| Fabric API | 0.91.1+1.20.3 | Required runtime API | External dependency |
| MixinExtras Fabric | 0.4.1 | Mixin support | Embedded library with its notice |
| REI API | 14.0.680 | Optional compile-only API reference | Not packaged or distributed with this JAR. MIT, [Roughly Enough Items project](https://modrinth.com/mod/roughly-enough-items) |
| REI geometry API | 0.6.1 | Optional compile-only API signature dependency | Not bundled |
| Architectury API | 11.0.8 | Optional compile-only API signature dependency | Not bundled |
| Jade API | 13.2.1 | Optional compile-only API reference | Not packaged or distributed with this JAR. CC BY-NC-SA 4.0, [Jade project](https://modrinth.com/mod/jade) |

Porting Lib is not configured as a dependency and is not embedded. The release artifact must contain no optional integration jars.
