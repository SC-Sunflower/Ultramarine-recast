# Third-party notices and corresponding sources

The application code, original creative assets and bundled libraries have separate
licenses. The BSD code license and CC BY-NC asset conditions do not relicense the
libraries below. You may modify/relink the library portions and reverse engineer
those portions for debugging your modifications under their LGPL terms; the asset
license does not restrict those rights. No library has been shaded or modified.

| Library | Distributed version | License | Source |
| --- | --- | --- | --- |
| Porting Lib and its modules | 2.3.8+1.20.1 | LGPL-2.1-or-later, as explicitly stated in the shipped LICENSE | [source revision](https://github.com/Fabricators-of-Create/Porting-Lib/tree/2625fdeeb87c18ac1d24f9280688136c8e7b6924) |
| Night Config core and toml | 3.6.6 | LGPL-3.0, see upstream license | [v3.6.6 source](https://github.com/TheElectronWill/night-config/tree/v3.6.6) |
| Reach Entity Attributes | 2.4.0 | MIT | [2.4.0 source](https://github.com/JamiesWhiteShirt/reach-entity-attributes/tree/2.4.0) |
| MixinExtras | 0.4.0-beta.2 | MIT | [0.4.0-beta.2 source](https://github.com/LlamaLad7/MixinExtras/tree/0.4.0-beta.2) |

Porting Lib's exact shipped notice is retained in licenses/PORTING-LIB-LICENSE.txt.
Night Config, Reach Entity Attributes and MixinExtras notices, plus full LGPL/GPL
and Creative Commons texts, are in licenses/. The two Night Config JARs lack
license metadata in their generated fabric.mod.json; their source license is
preserved here rather than inferred from that omission.

Porting Lib source revision 2625fdeeb87c18ac1d24f9280688136c8e7b6924 declares
mod_version 2.3.8, Minecraft 1.20.1 and the matching StructureTemplate fix. The
next commit after the release bumps the version. It is the identified release
source basis; byte-for-byte reproducible rebuilding of the upstream binary was
not tested. The aggregate binary's SHA-512 is pinned in
scripts/release-dependencies.json.

A distribution must offer the corresponding sources alongside these binaries.
The release/third-party-sources directory contains the complete downloaded source
archives and SHA256SUMS.txt. The exact download URLs, revisions and SHA-256 values
are retained in licenses/third-party-sources.json. Upload those files with any
GitHub Release containing the bundled 1.20.1 binary. A mod platform that cannot
host source archives must have a durable release/source download link in the
project description, subject to the relevant license conditions.

The libraries remain separate nested JARs. To use a modified compatible version,
rebuild this project's fully available code with the replacement library and
updated dependency pin, or place a compatible external version in Fabric's mods
folder if Loader can satisfy every module constraint. The release validator
pins the official dependency for the maintainer's normal release flow; it is not
DRM or a restriction on recipients' modification/relinking rights. Modified
builds should identify their changes and retain applicable notices.

Fabric API, Fabric Loader, REI, Jade and Patchouli retain their own licenses.
They are external runtime/compile dependencies unless a target's actual archive
explicitly embeds them. Minecraft, Mojang mappings and proprietary game binaries
are not distributed as part of this repository or its source release.
