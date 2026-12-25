![Slogan](https://i.imgur.com/KwxOCnO.png)

# PhantomBonk

Configurable phantom spawn blocking for Spigot and Paper servers.

Instead of one on/off toggle, you choose which spawn causes to block: `NATURAL`, `SPAWNER`, `SPAWNER_EGG`, `COMMAND` or `CUSTOM`. Out of the box only natural spawns are blocked and everything else is left alone.

## Install

1. Download `phantombonk-VERSION.jar`.
2. Put it in your server's `plugins` folder.
3. Restart the server.

## Configuration

`plugins/PhantomBonk/config.yml` sets the defaults for every world. A value of `true` blocks that spawn cause.

```yaml
default-rules:
  causes:
    NATURAL: true
    SPAWNER: false
    SPAWNER_EGG: false
    COMMAND: false
    CUSTOM: false
```

Per-world overrides only list what differs from the defaults. `disabled: true` lets phantoms spawn in that world with no checks at all.

```yaml
world-overrides:
  world_nether:
    disabled: true
  world_the_end:
    causes:
      NATURAL: false
```

Messages and the prefix are in the `messages` section and use `&` color codes.

## Commands

| Command | Permission | Default |
|:--------|:-----------|:-------:|
| `/phantombonk reload` | `phantombonk.reload` | OP |

You can also use `/pbonk reload` or `/bonk reload`.

Reloading applies config changes without a restart.

## Updates

PhantomBonk checks GitHub at startup, after a successful reload and every six hours by default. Updates appear in the console with a download link. Nothing is installed automatically.

```yaml
updater:
  enabled: true
  check-interval: 360 # minutes
```

Set `enabled` to `false` to turn checks off. The minimum is five minutes. Values of 300000 or higher are treated as milliseconds for compatibility with 1.2.1. Run `/bonk reload` to apply changes.

## Compatibility

Tested on Minecraft 1.21.6 to 26.2 with Spigot, Paper and forks. Phantom spawn causes were added in 1.21.6, so older versions are not supported. Newer versions will likely work but are untested.

## Issues

Found a bug or have a suggestion? [Open an issue](https://github.com/larroxtv/PhantomBonk/issues).
