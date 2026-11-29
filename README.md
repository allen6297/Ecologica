# Ecologica

Ecologica is a NeoForge mod for Minecraft 26.3 (mod id `ecologica`). Geology and ecology are one system: the ground decides what can live there, and living things change the ground.

The design, including the three principles borrowed from Klei Wright's essay ["How can we make Minecraft feel alive? (It isn't structures)"](https://youtu.be/cBmt2FNP1Ug), is in [`docs/DESIGN.md`](docs/DESIGN.md).

What is in the game:

- **Bog iron**, a soft iron concretion in wetland mud. It generates in swamps and mangrove swamps, is mined with a shovel, and the raw item smelts to an iron ingot.
- **Fen moss**, a living skin on that mud. A patch of four or more turns the mud under it into peat, and turns peat into bog iron, until three concretions are nearby. Strip the patch and the seep stops.
- **Peat**, the fen's organic layer. Shovel it up and it burns in a furnace for 800 ticks, four items. Leave a placed peat block with no moss and no water against it and it becomes dried fen soil. Water against that crust turns it back into mud.
- **Tundra ground** in snowy plains (the `ecologica:has_greenstone` tag). Soil and ordinary stone become deepslate up to the surface. Smooth basalt disks are the greenstone belts. Each belt has smooth basalt iron ore, one raw iron block, and a short vein of ore continuing down.
- **Sprouted glow lichen**. Bone meal on glow lichen sprouts it and keeps the faces it already had. In sunlight it turns the rock it holds into gravel, then sand, then dirt, and it spreads its own faces onto adjacent rock. Ordinary glow lichen in snowy plains (`ecologica:has_sprouted_lichen`) does the same on its own, slowly, about once a Minecraft day per block. Shears pause it. Mud is left alone. Smelting lichen gives phosphorus, which crafts into a glow ink sac.

- **Muskox** spawn in herds of three to five in snowy plains (`ecologica:has_muskox`). They eat ordinary glow lichen and leave the sprouted kind. Adults walk back toward the herd, and when a wolf comes near a calf they take places in a ring around it. Shearing a muskox that has eaten, and that is not packed in with four other muskox, drops qiviut. A crowded group gives nothing. The body drops leather, not meat.
- **Wolves** can hunt muskox. After a wolf kills one, it stops taking animal targets for two Minecraft days.

- **Tundra moss** follows gravel, sand, and dirt in the same biomes as sprouted lichen. It does not sit on intact stone. Where two or more moss stand on dirt, one can become an orange or yellow stunted shrub. The shrub only holds on dirt.

- **Dwarf spruce** grows from a spruce sapling's second stage in snowy taiga (`ecologica:has_lichen_woodland`). The trunk is three vanilla spruce logs and a small crown of spruce leaves. There is no custom dwarf log. One short tree also generates per chunk there.

The pale woodland sky, pine, the long breeding period after a death, and polar bears are not implemented yet. The muskox is still a plain quadruped with a placeholder texture. The orange and yellow shrubs use Klei Wright's shrub textures on the existing cross model.

## Requirements

- JDK 25, 64-bit. Minecraft 26.3 ships Java 25 to players, so the mod targets Java 25.
- A display is required for `runClient`. The data generator and `build` do not need one.

## Build and run

The Gradle wrapper is included. The first run downloads Minecraft, NeoForge, and the toolchain. That takes a while.

```bash
./gradlew build
```

Produces `build/libs/ecologica-0.9.0.jar`.

```bash
./gradlew runData
```

Regenerates models, language, loot, recipes, tags, and worldgen JSON into `src/generated/resources`. Those files are committed. Run this after changing anything under `datagen` or `worldgen`.

```bash
./gradlew runClient
```

Launches a Minecraft client with the mod loaded. The fen blocks, smooth basalt iron ore, sprouted and sheared glow lichen, and phosphorus are on the **Ecologica** creative tab. The client needs Java 25. An IDE run configuration still pointed at Java 21 fails before the game starts.

In a survival world, look in a swamp or mangrove swamp. Bog iron is between Y=48 and Y=68 in dirt, mud, clay, or peat, and it is dug with a shovel. A pickaxe does not collect it. Peat generates a little higher, about Y=60 to Y=72, in mud, dirt, and clay. Fen moss generates as a carpet on those sediments.

To watch the loop without waiting, run `/gamerule randomTickSpeed 300` and place four or more fen moss on mud. The mud becomes peat, then the peat becomes bog iron, and new iron pauses once three concretions are nearby. Break the moss and leave the peat in the air: it dries into dried fen soil. Put water against that crust and it becomes mud again. Peat in a furnace smelts four items.

```bash
./gradlew runServer
```

Launches a dedicated server.

```bash
./gradlew runGameTestServer
```

Runs the fen, tundra, muskox, succession, and dwarf spruce tests. The spruce tests cover the short trunk, the woodland tag, the first sapling stage, and stripping.

Import the repository as a Gradle project in IntelliJ IDEA or Eclipse. If libraries look missing, run `./gradlew --refresh-dependencies`.

Mojang's official names are used for Minecraft methods and fields. Those names are under Mojang's mapping license: <https://github.com/NeoForged/NeoForm/blob/main/Mojang.md>.

The project follows the [NeoForge 26.3 ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle): ModDevGradle 2.0.148, NeoForge 26.3.0.118, Java 25. Data generation is `./gradlew runData`, which runs the MDK's `clientData` configuration and writes both client and server data.

## License

Ecologica is licensed under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). The full legal text is [`LICENSE`](LICENSE). You may share and adapt the mod for non-commercial use if you credit the authors and license your adaptations under the same terms. `mod_license` in `gradle.properties` is `CC BY-NC-SA 4.0`, and that value is written into `neoforge.mods.toml`.

The unmodified MDK template is covered by the template license NeoForged ships with it (MIT, copyright NeoForged). That grant covers the template, not Ecologica as a whole.

## Art

Some block textures and the lichen models come from Klei Wright's [Tundra Game Drop Assets](https://www.planetminecraft.com/texture-pack/tundra-game-drop-assets/), linked from the video ["How can we make Minecraft feel alive? (It isn't structures)"](https://youtu.be/cBmt2FNP1Ug). The pack page states the license as CC BY-NC-SA 4.0, the same license as [Matcha Flavoured](https://modrinth.com/project/QI0EmgZ1), which Modrinth lists as CC-BY-NC-SA-4.0. Sprouted and sheared lichen use that ground-lichen model, rotated onto each face. The file-by-file list, including what was only renamed into this mod's namespace and what was left unused, is in [`CREDITS.md`](CREDITS.md).

Still placeholders, because the pack has no matching file: bog iron ore, fen moss, peat, dried fen soil, raw bog iron, phosphorus, qiviut, and the muskox (texture and model). The pack's muskox is an OptiFine cow model, so it does not fit this mod's quadruped.
