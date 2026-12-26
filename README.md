# Satchel

A backpack mod for Fabric and NeoForge. Satchels come in five sizes, can be worn on your back next to armour or an elytra, and can pick up items on their own.

![A worn satchel from behind](docs/worn.png)

## Features

- Five tiers: leather (18 slots), copper (27), iron (36), diamond (45) and netherite (54).
- A back slot in the inventory, so your chestplate or elytra stays on.
- Other players see it on your back, with its tier and colour.
- Auto-pickup with a filter of 9 items.
- Search, sort and a button that moves in everything the satchel already has some of, except from the hotbar.
- Can be dyed like leather armour and washed in a cauldron.
- Upgrading keeps the contents and the colour.
- Lost satchels in some chests, for example in dungeons, mineshafts and shipwrecks.

![The inside of a satchel](docs/screen.png)

## Requirements

Minecraft 26.3, and the mod has to be on the server and on every client.

| | Fabric | NeoForge |
| --- | --- | --- |
| Loader | 0.20.1 or newer | 26.3.0.119 or newer |
| Also needed | Fabric API, Fabric Language Kotlin 1.14.2+kotlin.2.4.21 or newer | Kotlin for Forge 6.6.0 or newer |

## Install

Put the jar for your loader in the `mods` folder, `satchel-fabric-1.0.0.jar` or `satchel-neoforge-1.0.0.jar`, together with the mods from the table.

## How to use

- Right click opens the satchel in your hand.
- Sneak and right click puts it on, or swaps it with the one you wear.
- `B` opens the worn satchel. The key can be changed in the controls.
- The Pickup panel on the left turns auto-pickup on and off. With an empty filter it takes everything.

The first satchel is made from string, leather and a chest. The next ones take the previous satchel and four copper ingots, iron ingots or diamonds. The netherite one is made in a smithing table.

## Config

`config/satchel.json`, on a server the server's file counts.

| Key | Default | |
| --- | --- | --- |
| `auto_pickup` | true | If satchels can pick up items |
| `keep_on_death` | false | If a worn satchel stays on after dying |

## Good to know

- Satchels can't go into other satchels, shulker boxes or bundles, also not with a hopper.
- When a satchel item is destroyed, its contents drop.
- Not tested together with other backpack or inventory mods.

## Building

Needs Java 25.

```
./gradlew build                # both jars, runs the tests
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

The jars end up in `fabric/build/libs` and `neoforge/build/libs`.

## License

MIT
