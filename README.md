## Features
### Customize the appearance of the debug screen
- Switch between grouped and individual alignment.
- Switch background behind groups.
- Toggle titles above groups and colored lines next to groups.
- And more…

### Customize the content of the debug screen
- Select from 30 templates.
- Reorder groups and individual lines.
- Fully customize every line, like `FPS`: `{fps}/{fps.max}`.
- All 400+ variables are documented in-game.

### Select from 5 presets
- Default preset.
- Vanilla "default" and "performance" presets in the old (before 26.4) and new (since 26.4) styles.

## Mods and libraries
### Required
- [Fabric API](https://modrinth.com/mod/fabric-api)

### Included
- [Frosty Lib](https://github.com/thefrostypixel/Frosty-Lib)

### Recommended
- [Mod Menu](https://modrinth.com/mod/modmenu)

## Building
### `./fetch`
Pull the latest built version of Frosty Lib if it is placed in the same folder as Custom Debug Screen.

### `./build`
Run `./fetch` and build for all supported versions. Places mod-jars in `out/`.

### `./run [<version>]`
Run `./fetch` and build and start a client running the given Minecraft version, or to the default version if none is provided.

### `./ver [<version>]`
Switches to the given Minecraft version, or to the default version if none is provided. The default version should be selected when commiting to git.
