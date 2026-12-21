[![Client](https://img.shields.io/badge/Client-blue?logo=data:image/svg+xml;base64,PHN2ZyB2aWV3Qm94PSIwIDAgMTYgMTYiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSJ3aGl0ZSIgc3Ryb2tlLXdpZHRoPSIxIiBzdHJva2UtbGluZWNhcD0icm91bmQiIHN0cm9rZS1saW5lam9pbj0icm91bmQiIGQ9Ik0yLjUgMmExLjUgMS41IDAgMCAwIC0xLjUgMS41djVhMS41IDEuNSAwIDAgMCAxLjUgMS41aDExYTEuNSAxLjUgMCAwIDAgMS41IC0xLjV2LTVhMS41IDEuNSAwIDAgMCAtMS41IC0xLjV6TTggMTB2NE01IDE0aDYiLz48L3N2Zz4=)]()
[![Fabric](https://img.shields.io/badge/Fabric-DBD0D4?logo=data:image/svg+xml;base64,PHN2ZyB2aWV3Qm94PSIwIDAgMTQgMTQiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSIjMDAwIiBzdHJva2Utd2lkdGg9Ii44IiBkPSJNNy44NSAzYy0uODUgLjUgLTIuMDUgMS4yIC0zLjg1IDNsLTIgMmMtMSAxIC0xIDIgMCAzbDEuNSAxLjVjMSAxIDIgMSAzIDBsMiAtMmMyIC0yIDMuNSAtMi41IDQuNSAtMy41YS43NSAuNzUgMCAxIDAgLTEuNSAtMS41YS43NSAuNzUgMCAxIDAgMS41IDEuNW0wIC0xLjVsLTQuNSAtNC41YS43NSAuNzUgMCAxIDAgLTEuNSAxLjVsNC41IDQuNSIvPjwvc3ZnPg==)](https://fabricmc.net)
[![26.4](https://img.shields.io/badge/26.1%E2%80%AF–%E2%80%AF26.4.1-34AA2F)](https://github.com/thefrostypixel/Custom-Debug-Screen/releases/latest)
<br>
[![GitHub](https://img.shields.io/github/downloads/thefrostypixel/Custom-Debug-Screen/total?logo=github&logoColor=white&label=GitHub&labelColor=0A241B&color=0A241B)](https://github.com/thefrostypixel/Custom-Debug-Screen)
[![CurseForge](https://img.shields.io/curseforge/dt/1857996?logo=curseforge&logoColor=white&label=CurseForge&labelColor=EB622B&color=EB622B)](https://curseforge.com/minecraft/mc-mods/custom-debug-screen)
<!--[![Modrinth](https://img.shields.io/modrinth/dt/zdpUa4Xq?logo=modrinth&logoColor=white&label=Modrinth&labelColor=00AF5C&color=00AF5C)](https://modrinth.com/mod/custom-debug-screen)-->

Customize the appearance and content of the debug screen (F3 overlay).

## Features
### Appearance
- Switch between grouped and individual alignment.
- Toggle backgrounds behind groups or individual lines.
- Toggle titles and colored lines / text.
- Reduce debug messages to only warnings and errors.
- Set the visibility of all visualizers, including those not offered in Vanilla.
- And more…

### Content
- Pin groups and reorder content.
- Create new groups / entries or select from 30 templates.
- Fully customize every line using over 400 variables, like `FPS`: `{fps}/{fps.max}`.
    - All vanilla metrics and additional variables such as Overworld / Nether coordinates.
    - Configurable rounding and decimal places.
    - Fully documented in game.

### Presets
- Custom Debug Screen's default preset.
- Vanilla "default" and "performance" presets in the old (before 26.4) and new (since 26.4) styles.

## Mods and libraries
### Required
- [Fabric API](https://modrinth.com/mod/fabric-api)

### Included
- [Frosty Lib](https://github.com/thefrostypixel/Frosty-Lib)

### Recommended
- [Mod Menu](https://modrinth.com/mod/modmenu)

## Building
### `./build`
Build for all supported versions. Places mod-jars in `out/`.

### `./run [<version>]`
Build and start a client running the given Minecraft version, or to the default version if none is provided.

### `./ver [<version>]`
Switches to the given Minecraft version, or to the default version if none is provided. The default version should be selected when commiting to git.

### `./fetch`
Pull the latest built version of Frosty Lib if it is placed in the same folder as Custom Debug Screen.
