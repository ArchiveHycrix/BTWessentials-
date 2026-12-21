# Development resources

| Resource | How the project uses it |
| --- | --- |
| Uploaded BTW Gradle example | Gradle 8.6 wrapper, Tiny Remapper 0.8.6+local, the legacy intermediary → named mapping sequence and the BTW-over-vanilla client overlay. Its properties target CE 3.1.0 despite the archive label. |
| Uploaded BTW API examples | Uses the same BTWAddon entrypoint, initialization style and client Mixin mechanism. This archive already specifies CE 3.1.1 and Loader 0.18.4 in its properties. |
| Uploaded CE 3.1.1 Javadoc | Signatures of the debug registry, render classes, player methods, collision queries and GUI classes. |
| Modrinth CE 3.1.1 intermediary and release | Compiled CE implementation used for code inspection/build and the normal release used for the direct-launch test. |
| Community mappings 1.0.3 | Maps the 1.6.4 intermediary names to legacy net.minecraft.src names. |

The sample build's Loom 1.4-SNAPSHOT plugin could not be resolved in the initial build. The included Gradle project runs the community remapper directly as a local Java build tool and pins all input archives. The installed JAR contains addon classes, metadata, runtime assets, index and license notices. Download URLs and exact SHA-256 checksums are in `tools/dependencies.json`.

- [CE 3.1.1 release and development artifacts](https://modrinth.com/mod/btwce/version/3.1.1)
- [BTW Community Maven repository](https://github.com/BTW-Community/btw-mvn)
- [Legacy Fabric intermediary](https://maven.legacyfabric.net/net/legacyfabric/intermediary/1.6.4/)
- [Fabric Loader mod metadata](https://wiki.fabricmc.net/documentation:fabric_mod_json_spec)
- [Gradle Wrapper](https://github.com/gradle/gradle) (Apache 2.0)
- [Tiny Remapper](https://github.com/FabricMC/tiny-remapper) (LGPL 3.0). The binary included in the community template is bundled as a separate development tool.
- Community example template dedication in `tools/TEMPLATE-LICENSE.txt`.

## Minecraft 1.6.4 sound metadata

- [Mojang version manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json) → entry 1.6.4 → assetIndex [legacy](https://launchermeta.mojang.com/v1/packages/770572e819335b6c0a053f8378ad88eda189fc14/legacy.json).
- The game reads the pinned subset in `src/main/resources/archive_essentials/legacy.tsv` to avoid repeated manifest downloads. Each line contains the path below sound/, SHA-1 and size in bytes. The download URL follows `https://resources.download.minecraft.net/<first two hash digits>/<full SHA-1>`.
- Run `python tools/verify_index.py` to verify the pinned descriptors against the official metadata. The optional checker reads three JSON documents. The client requires no Python installation.
- Code inspected in the remapped CE client includes SoundManager, SoundPool, SoundPoolURLConnection, DefaultResourcePack, api.util.SoundManager, entity classes and BTWEffectManager. The supplied Javadoc describes signatures. The runtime code determines the sound paths and identifiers.

## 1.1.0 integration

- The API examples use BTWAddon.initialize. Version 1.1.0 used client-only metadata. The template wrapper and mappings are unchanged. The ASM license for the development remapper is in tools/licenses/ASM.txt.
- Verified against PlayerModel documentation and the CE implementation of AbstractClientPlayer, RenderPlayer, ModelBiped, ItemRenderer, ImageBufferDownload, EarsBTWCE and LayerEars. The built-in textures are resource references under assets/btw/textures/entity/player, with a lower-case domain. The addon only supplies local textures for the active client player.
- The CE branch in EntityPlayerSP.onLivingUpdate uses the alternative-use key as an edge for sprint. The addon substitutes the sprint request at those reads, leaving the individual survival checks in the game. MovementInputFromOptions still applies the native sneak slowdown.
- DebugRegistry, DebugInfoSection and GuiIngame provide existing debug sections, page inputs, graphs and data providers. The addon replaces only the ordinary text layout when the enhanced view is selected. Zoom runs after the world's own FOV calculation. No camera preference is written back.

## 1.2.0

The same addon now declares both environments. Common Mixins handle transport and server inspection. Rendering, AWT startup and input are client gated. See TEST_REPORT.md at the project root for the field and method inventory. The BTW release used for inspection and normal launch was `https://cdn.modrinth.com/data/PiC4CKoa/versions/zLnGXEI4/btwce-3.1.1.jar`. The runtime artwork lives under assets/archive_essentials. The editable artwork is delivered separately.
