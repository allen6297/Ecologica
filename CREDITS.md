# Credits

Ecologica is licensed under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). The legal text is in [`LICENSE`](LICENSE).

## Tundra Game Drop Assets

Creator: Klei Wright (`klei_wright` on Planet Minecraft, [Klei_Wright on YouTube](https://www.youtube.com/@kleiwright)).

Source: [Tundra Game Drop Assets](https://www.planetminecraft.com/texture-pack/tundra-game-drop-assets/), the pack linked from the description of ["How can we make Minecraft feel alive? (It isn't structures)"](https://youtu.be/cBmt2FNP1Ug). The download used here is the author's file `tundrarp.zip` from that page (`https://static.planetminecraft.com/files/resource_media/texture/tundrarp.zip`).

License stated on that page: CC BY-NC-SA 4.0, "the same license as matcha," which is [Matcha Flavoured](https://modrinth.com/project/QI0EmgZ1). Modrinth lists Matcha Flavoured as CC-BY-NC-SA-4.0. The pack page also says the muskox models started from Parrie43's [Prettier Cows](https://www.planetminecraft.com/texture-pack/prettier-cows/). Those cow rigs are not included in this mod.

### Files copied from the pack

Pixels were not edited. Texture paths in the sprouted-lichen model were rewritten from `minecraft:` to `ecologica:`.

| Pack file | File in this mod | Change |
| --- | --- | --- |
| `textures/block/orange_shrub.png` | `textures/block/orange_stunted_shrub.png` | Renamed into the mod namespace. Still used by the existing cross model. |
| `textures/block/yellow_shrub.png` | `textures/block/yellow_stunted_shrub.png` | Renamed. Still used by the existing cross model. |
| `textures/block/yellow_moss.png` | `textures/block/tundra_moss.png` | Renamed. Still used by the existing carpet model. |
| `textures/block/smooth_basalt_iron_ore.png` | `textures/block/smooth_basalt_iron_ore.png` | Renamed into the mod namespace. Still used by the existing cube model. |
| `textures/block/glow_lichen.png` | `textures/block/sprouted_glow_lichen.png` | Renamed. Particle texture for the sprouted lichen. |
| `textures/block/glow_lichen.png` | `textures/block/sheared_glow_lichen.png` | Same source file, copied again. Sheared lichen uses the ground-lichen shape with this sparser texture on every face. |
| `textures/block/glow_lichen_ground.png` | `textures/block/sprouted_glow_lichen_fan.png` | Renamed. Fan texture for the ground-lichen model. |
| `textures/block/glow_lichen_ground_flat.png` | `textures/block/sprouted_glow_lichen_mat.png` | Renamed. Mat texture for the ground-lichen model. |
| `models/block/glow_lichen_ground.json` | generated `models/block/sprouted_glow_lichen.json` and `models/block/sheared_glow_lichen.json` | Geometry kept. Texture ids rewritten into this mod. The blockstate turns that floor model onto each multiface side, because the pack's wall models point some faces at a texture named `missing`. |

### Pack files not used

These do not match a block or item this mod draws itself. Vanilla blocks are left alone, so ice, wool, and the glow ink sac stay vanilla.

- `textures/block/stunted_red_shrub.png` (the orange shrub texture was the closer color match for the one orange shrub)
- `textures/block/dwarfed_spruce_log_end.png`, `dwarfed_spruce_post_end.png`, `stripped_dwarfed_spruce_log_end.png`, `stripped_dwarfed_spruce_post_end.png` (there is no custom dwarf log)
- `textures/block/packed_ice.png`, `white_ice.png`, `orange_wool.png`, `red_wool.png`
- `textures/item/glow_ink_sac.png`
- `textures/block/glow_lichen_ceiling.png` and the numbered lichen variants, and their models and blockstate
- `textures/entity/cow/muskox_brown.png`, `muskox_baby.png`, `muskox_cow_base_black.png`, `muskox_cow_base_brown.png`
- `optifine/cem/cold_cow.jem`, `cold_cow_baby.jem`, `cold_cow_old_model.jem`

The muskox art is an OptiFine cow model (96×96 and 64×64 textures) built from Parrie43's cow rig. This mod's muskox is a NeoForge quadruped with a 64×32 layout, so that texture and those models would not line up. The muskox texture and model stay placeholders.

### Still drawn for this mod

Bog iron ore, fen moss, peat, dried fen soil, raw bog iron, phosphorus, qiviut, and the muskox spawn egg are original placeholder textures. They are not from the pack.
