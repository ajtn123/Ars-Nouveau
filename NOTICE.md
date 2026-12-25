# Notices

[Ars Nouveau](https://github.com/baileyholl/Ars-Nouveau) is by BaileyH and contributors and licensed under LGPL-3.0 (`license.txt`, in JARs `LICENSES/LGPL-3.0.txt`), which adds permissions to [GPL-3.0](LICENSES/GPL-3.0.txt). This fork is based on version 5.4.1 at `9f77918`, the last revision before upstream reserved its art and later its code.

GTOCEuM has modified it since December 5, 2026. It ports the mod to Minecraft 26.1.2 and NeoForge, adds gameplay from the GTO Edition and replaces the pathfinding of Starbuncles and Amethyst Golems. These changes and the new art are under LGPL-3.0 too. `node tools/large-source-jar.mjs` draws the large Source jar. The source of a JAR is the commit it was built from in the [fork](https://github.com/ajtn123/Ars-Nouveau).

## Included from other projects

| What, in `com/hollingsworth/arsnouveau/` | From | License |
| --- | --- | --- |
| Gameplay changes, such as the large Source jar's behavior | [GTO Edition](https://github.com/GregTech-Odyssey/Ars-Nouveau-gto) by GregTech Odyssey, up to `93dce87b9` | LGPL-3.0 |
| Behavior of the AE2 Source devices | [Ars Énergistique](https://github.com/62832/ArsEnergistique) by 90, dkmk100 and contributors, through the GTO Edition | LGPL-3.0 |
| `client/gui/radial_menu/GuiRadialMenu` | David Quintana | [BSD-3-Clause](LICENSES/BSD-3-Clause-radial-menu.txt) |
| `common/util/EasingManager` | React Native by Facebook, `findIntervalBorderIndex` from bisection by Boris Chumichev | [MIT](LICENSES/MIT-React-Native.txt), [MIT](LICENSES/MIT-bisection.txt) |
| `common/light/` | [LambDynamicLights](https://github.com/LambdAurora/LambDynamicLights) by LambdAurora | [MIT](LICENSES/MIT-LambDynamicLights.txt) |
| `common/camera/`, `common/mixin/camera/`, `ScryerCamera` and its packets | [SecurityCraft](https://github.com/Geforce132/SecurityCraft) | [MIT](LICENSES/MIT-SecurityCraft.txt) |
| `api/ANFakePlayer`, `client/gui/Color` | [Create](https://github.com/Creators-of-Create/Create) | [MIT](LICENSES/MIT-Create.txt) |
| `SpellUtil.calcAOEBlocks`, `BounceEffect` | [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct) by SlimeKnights | [MIT](LICENSES/MIT-Tinkers-Construct.txt) |
| `client/particle/ParticleColor`, `client/particle/ColorParticleTypeData` | [ElementalCraft](https://github.com/Sirttas/ElementalCraft) by Sirttas | [LGPL-2.1](LICENSES/LGPL-2.1.txt) |
| `client/gui/documentation/widget/` | Nuggets 1.1.0.48 by BaileyH | [CC0-1.0](LICENSES/CC0-1.0.txt) |
| Search library in `org/apache/lucene/ars_nouveau/` of the JAR, unchanged except for its package | [Apache Lucene](https://github.com/apache/lucene/tree/releases/lucene/10.1.0) 10.1.0 by The Apache Software Foundation | Apache-2.0, in JARs `LICENSES/Apache-2.0-Lucene.txt` with Lucene's own notice beside it |
