# Create Adapted Registry Fix

A **temporary, unofficial** fix for [Create: Adapted](https://www.curseforge.com/minecraft/mc-mods/create-adapted)
by AlexSensey / BugsGify ([source code](https://github.com/AlexSensey/create-adapted)), an unofficial adaptation of
[Create](https://github.com/Creators-of-Create/Create) for newer Minecraft versions.

> This mod is only meant to be used until the problem is fixed in Create: Adapted itself.
> Once an official release includes the fix, remove this mod.

## What is fixed

### Server crash with enchanted items

In Create: Adapted 1.31 (Minecraft 26.3), a package containing an enchanted item crashes the server when it goes
through a Frogport:

```text
java.lang.IllegalStateException: Can't access registry minecraft:enchantment
    at ...packagePort.frogport.FrogportBlockEntity.write(FrogportBlockEntity.java:348)
```

Enchantments are defined in the world registries. The Frogport saves its package without those registries, so encoding
the item fails. The Packager had the same problem, which was fixed in Create: Adapted 1.29.

The same flaw exists in five classes, all patched here:

| Feature | Class |
| --- | --- |
| Frogport | `FrogportBlockEntity` |
| Packages on chain conveyors | `ChainConveyorPackage` |
| Brass tunnel | `BrassTunnelBlockEntity` |
| Schematicannon, missing item | `SchematicannonBlockEntity` |
| Schematicannon, launched item | `LaunchedItem` |

### Client crash when a Create block is broken

The block breaking overlay can render a Create model after its block has become air. The model then reads a property
that air does not have ([issue #6](https://github.com/AlexSensey/create-adapted/issues/6)):

```text
java.lang.IllegalArgumentException: Cannot get property ... as it does not exist in Block{minecraft:air}
    at ...crafter.CrafterCTBehaviour.getShift
```

Create: Adapted 1.31 fixed this for belts only. This mod guards the other custom block models: connected textures
(including Mechanical Crafters and casings), copycats, table cloths, tracks, fluid tanks, girders and pipes.

### Item Vault model reading the world from the wrong thread

While building chunk meshes on worker threads, the Item Vault model looked up its controller in the live world instead
of the snapshot made for that thread. This is unsafe while chunks are loading, and could cause occasional client
crashes near vaults. This one was found by reading the code: no crash report has confirmed it so far.

## Installation

- Requires Minecraft 26.3, NeoForge and Create: Adapted 1.31.
- Back up your world.
- Put the jar in `mods`, next to Create: Adapted, on the server **and** on every client.

The server needs this mod to stop the enchanted item crash. Clients need it for the two rendering fixes, and to display
packages that contain enchanted items.

The first time each fix is used, the log shows a line containing `Fix active:`. The block breaking fix only logs when it
prevents a crash.

The fix prevents new crashes. It cannot restore Frogport data already lost in earlier ones.

## Building

With JDK 25 and Gradle, put the Create: Adapted jar in `libs/`, then run `gradle build`.

## Credits and license

Create: Adapted is developed by AlexSensey / BugsGify, and Create by The Create Team. This project is not affiliated
with either of them and includes none of their code or assets. Please do not report issues caused by this fix to them.

Licensed under the [MIT License](LICENSE).
