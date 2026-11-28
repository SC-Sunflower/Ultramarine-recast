# Version implementation scope

0.7.0.1fixed targets Fabric on Minecraft 1.20 through 1.20.6, 1.21 through
1.21.11, 26.1/26.1.1/26.1.2, 26.2 and 26.3. This is 24 exact releases as
listed by Mojang's version manifest. There is no Forge/NeoForge work in this
request. Older unrelated version plans have been removed from the active scope.

The root project is the 1.20.1 implementation. Independent version projects
under versions/ retain real API adaptations, storage semantics and the correct
resource formats; versions/targets.json maps exact targets to source projects.
26.1 patch targets may share source while each compilation and runtime is
verified separately. Future patch releases require a new compatibility review.

VERSION_SUPPORT.md records build, runtime and world evidence. A folder, a branch,
a dependency range or an old JAR is not a delivered support claim. Never edit
Porting Lib's compatibility metadata to bypass Loader checks. Modern versions
must set actual registry IDs before object construction and must not install a
global dummy-ID Mixin.

Before stable promotion: complete target builds and artifacts; run the exact
runtime, data reload and world lifecycle checks; perform client menu, visual,
optional integration, old-save-copy and multiplayer regressions; verify remote
CI; prepare mixed-license platform metadata and corresponding library sources.
The validated subset can be reviewed as development source while other targets
are being implemented, with status disclosed precisely.
