# plugin-hider

Small plugin that hides chosen commands from players who are not op and do not have `plugin-hider.bypass`. A hidden command does not show in tab completion, and the plugin blocks it if a player types it and sends the `message` from `config.yml`. This project uses my plugin template ( https://github.com/Razbary/plugin-template ).

## Commands

| Command | Who can use it | What it does |
| --- | --- | --- |
| `/reloadconfig` | Ops ( `plugin-hider.reload` ) | Reads `config.yml` again, rebuilds the hidden list, and updates the tab list of all online players |

## Permissions

| Permission | Default | What it does |
| --- | --- | --- |
| `plugin-hider.bypass` | op | The player sees and can use all commands. Nothing is hidden or blocked for this player. |
| `plugin-hider.reload` | op | The player can run `/reloadconfig`. |

Operators always bypass the hider. You do not need to give them `plugin-hider.bypass`.

## Config

```yaml
message: "<red>You cannot use this command.</red>"

commands:
  - help
  - pl

namespaces:
  - minecraft
```

`message` is the text a player gets when they type a hidden command. It supports MiniMessage. Named colors, hex colors, decorations, hover text, and click actions all work.

`commands` matches a command name in any namespace. The entry `w` hides both `w` and `minecraft:w`. Use this list when you know the name the player types, but not the plugin that owns it. The plugin does not add aliases for you. To hide `msg`, `tell` and `w`, put all three names in the list.

`namespaces` selects commands by namespace, the part before the colon.

| Entry | Hides |
| --- | --- |
| `minecraft:w` | Only `minecraft:w`. A plain `w` from another plugin stays visible and runs. |
| `minecraft` | Every command in the `minecraft` namespace, for example `minecraft:w` and `minecraft:help`. |

Use the colon form to hide one command from one plugin. Use the plain form to hide a whole plugin.

`commands` looks at the command name only. It cannot tell which plugin owns the command. `namespaces` looks at the plugin name. It can hide one plugin's command and keep another plugin's command with the same name.

Both lists ignore case and a leading `/`. Put quotes around a name that YAML reads as a keyword or a symbol, for example `- "?"` or `- "true"`. A missing or empty list hides nothing.

On start and on reload, the console shows the number of hidden commands and their names. If an entry matches no command, the console shows `Config entry '<name>' did not match any command.` The plugin reads the command list one tick after it starts, so commands from plugins that start a little later are still covered.

## Install

1. Copy `plugin-hider-1.0.0.jar` into the server's `plugins/` folder.
2. Restart the server. The first start copies `config.yml` to `plugins/plugin-hider/config.yml`.
3. Edit that file to choose the commands to hide.
4. Run `/reloadconfig` to load your edits without a restart.

## Build

With JDK 25 on `JAVA_HOME` and Gradle 9:

```bash
gradle build
```

The jar is written to `build/libs/plugin-hider-1.0.0.jar`. The build downloads the Paper API from `https://repo.papermc.io/repository/maven-public/`.

## Layout

```
settings.gradle.kts                name, version, main class, API, Java level
build.gradle.kts                   Paper repository, Java toolchain, plugin.yml values
src/main/resources/
  plugin.yml                       plugin manifest and permissions
  config.yml                       default config, copied on first start
src/main/java/razbary/hider/hider/
  PluginHider.java                 hides, blocks, reloads, logs
  config/PluginConfig.java         typed config reads and MiniMessage
```

## Use

There is no license. Do what you want. #opensourcetheworld
