# Third-party notices

| Component | Attribution | License |
| --- | --- | --- |
| MineColonies pathfinding in `common/entity/pathfinding` | [LDTTeam and MineColonies contributors](https://github.com/ldtteam/minecolonies). [Imported into Ars Nouveau](https://github.com/baileyholl/Ars-Nouveau/commit/d760566d73fe60c16650ce228ee7f5a39a0d8e18) and modified for Minecraft 26.1.2 by GTOCEuM on December 5, 2026. | [GPLv3 text](LICENSES/GPL-3.0.txt) · [Historical MineColonies license](https://github.com/ldtteam/minecolonies/blob/d1ebb34de4124bbba9f535c9e3b81b79639b89fd/LICENSE) |
| `GuiRadialMenu` | David Quintana | [BSD 3-Clause notice](LICENSES/radial-menu-BSD-3-Clause.txt) |
| React Native easing functions in `EasingManager` | Facebook, Inc. and its affiliates | [MIT license](LICENSES/ReactNative-Easing-MIT.txt) |
| `EasingManager.findIntervalBorderIndex` | Boris Chumichev | [MIT license](LICENSES/bisection-MIT.txt) |
| LambDynamicLights integration | LambdAurora | [MIT license](LICENSES/LambDynamicLights-MIT.txt) |
| Documentation GUI helpers adapted from Nuggets 1.1.0.48 | BaileyH. Adapted for Minecraft 26.1.2 by GTOCEuM. | [CC0 1.0 Universal](https://creativecommons.org/publicdomain/zero/1.0/legalcode) |
| GTO Edition gameplay changes, including large Source jar behavior | [GregTech Odyssey contributors](https://github.com/GregTech-Odyssey/Ars-Nouveau-gto/tree/dd90ba32e38db01f43dbb24b045133ef5c090d72). | [LGPLv3 notice](license.txt) |
| Ars Énergistique integration behavior | [90, dkmk100 and Ars Énergistique contributors](https://github.com/62832/ArsEnergistique), via [Ars Nouveau GTO Edition](https://github.com/GregTech-Odyssey/Ars-Nouveau-gto/tree/dd90ba32e38db01f43dbb24b045133ef5c090d72). | [LGPLv3 notice](license.txt) |

## Distribution of the combined port

The large Source jar uses original GTOCEuM artwork. Run `node tools/large-source-jar.mjs` to recreate its texture, models and blockstate. The generator reads no external images.

The combined port is distributed under [GPLv3](LICENSES/GPL-3.0.txt). Ars Nouveau's original [LGPLv3 notice](license.txt) and the licenses above accompany the distribution.

The corresponding source for a binary release is the exact release revision of the [GTOCEuM Ars Nouveau fork](https://github.com/ajtn123/Ars-Nouveau), including the build files and converted resources.
