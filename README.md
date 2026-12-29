# Podzol (modern port)

[![CurseForge downloads](https://cf.way2muchnoise.eu/1899395.svg)](https://www.curseforge.com/minecraft/mc-mods/podzol-modern)

A port of [NTNewHorizons/Podzol](https://github.com/NTNewHorizons/Podzol) (Minecraft 1.7.10) to 1.20.1 (Forge,
Fabric) and 1.21.1, 26.1.2, 26.2, 26.3 and 26.4 (NeoForge, Fabric). Not affiliated with Podzol's authors.

## Features

- **Creative noclip.** You fly through blocks in creative mode. Water and fire overlays are hidden while you do, you
  can place blocks where you stand, and the terrain stays drawn while your head is inside a block.
- **Long-range pick block.** In creative, pick block (middle click) picks blocks up to 256 blocks away when nothing is
  in normal reach.
- **Fast language switching.** Changing the language reloads only the language files, not every resource pack.
  With Sodium Extras or Chloride installed, their own switch does this and `fastLang` is greyed out.

## Installing

Noclip needs Podzol on the client and on the server. With it on only one side, noclip stays off and nothing else
changes. Pick block and language switching are client features and work on any server.

In multiplayer the server's `creativeNoclip` and `noclipPlaceInside` apply to everyone. You can also turn
`creativeNoclip` off for yourself in your own config. Noclip goes through the world border too.

Fabric needs Fabric API. Mod Menu is optional and adds the Config button.

## Configuration

`config/podzol.properties`, or in game through the Config button of the Mods list (NeoForge, Forge) or Mod Menu
(Fabric). Changes made in game apply when you press Done.

| Option | Default | Description |
|---|---|---|
| `creativeNoclip` | `true` | Noclip while flying in creative. |
| `noclipHideOverlays` | `true` | Hide block, water and fire overlays while noclipping. |
| `noclipPlaceInside` | `true` | Allow placing blocks inside noclipping players. |
| `noclipHideInsideFaces` | `true` | Keep the terrain drawn while the camera is inside a block. |
| `pickBlockRange` | `256` | Creative pick block range when nothing is in normal reach (0 to 1024, 0 = vanilla). |
| `fastLang` | `true` | Only reload language files when switching language. |

The `noclip*` options apply whenever a player is noclipping, including noclip from other mods.

## Building

`tools/build.sh all` builds every version; the jars land in `dist/dev/`. `tools/build.sh 26.2` builds one. Gradle
runs on Java 25 and also needs Java 17 and 21 installed.

License: [LGPL-2.1](LICENSE), as the original.
