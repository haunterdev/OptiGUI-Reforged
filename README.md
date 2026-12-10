# OptiGUI Reforged

Resource packs can give a container screen its own texture, chosen by the container, its custom name, the
biome, the height, the date, the mob it belongs to and more. OptiGUI Reforged reads OptiFine custom GUI
resource packs and OptiGUI resource packs.

OptiGUI Reforged is a 1.20.1 port of [OptiGUI](https://modrinth.com/mod/optigui) by opekope2.

This is a client side mod.

## Features

- Retextures any container screen (chests, barrels, furnaces, crafting tables, anvils, beacons, brewing
  stands, hoppers, shulker boxes, horses, villagers and modded containers), books and the hanging sign editor.
- OptiFine packs: `assets/minecraft/optifine/gui/container/**/*.properties`.
- OptiGUI packs: `assets/optigui/gui/**/*.ini`, also read from `assets/optigui_reforged/gui/`.
- Selectors: custom name (plain, wildcard or regex, with or without case), biome, height, date, player name,
  player biome and height, large or single chest, beacon level, book page, comparator output, horse, llama
  and villager variants, chest boat variants, and `if.mods` for packs that depend on another mod.
- Inspector key (F12 by default, under Controls, OptiGUI Reforged): copies the open screen's properties to
  the clipboard, for pack makers writing a new rule.

## Requirements

- Minecraft 1.20.1
- Forge 47.4.10 or newer

## Building

```
./gradlew build
```

The jar lands in `build/libs/`.

## License

MIT, the license of OptiGUI's source at 2.3.0-beta.9. See [LICENSE](LICENSE).

## Changes from the original

Compared with OptiGUI 2.3.0-beta.9 for Minecraft 1.20.1:

- Runs on Forge, with no Kotlin or Fabric API needed.
- A malformed line or file in a pack is skipped with a log line instead of failing the whole pack.
- The player and level are refreshed on respawn and dimension change.
- A chest rule without a `type` property matches a single chest.
- The inspector key copies the screen's properties to the clipboard; the feedback link in the original's
  toast is gone.
