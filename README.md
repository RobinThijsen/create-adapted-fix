# Create Adapted Registry Fix

A **temporary, unofficial** fix for [Create: Adapted](https://www.curseforge.com/minecraft/mc-mods/create-adapted)
by AlexSensey / BugsGify ([source code](https://github.com/AlexSensey/create-adapted)), an unofficial adaptation of
[Create](https://github.com/Creators-of-Create/Create) for newer Minecraft versions.

> This mod is only meant to be used until the problem is fixed in Create: Adapted itself.
> Once an official release includes the fix, remove this mod.

## The problem

In Create: Adapted 1.31 (Minecraft 26.3), a package containing an enchanted item crashes the server when it goes
through a Frogport:

```text
java.lang.IllegalStateException: Can't access registry minecraft:enchantment
    at ...packagePort.frogport.FrogportBlockEntity.write(FrogportBlockEntity.java:348)
```

Enchantments are defined in the world registries. The Frogport saves its package without those registries, so encoding
the item fails. The Packager had the same problem, which was fixed in Create: Adapted 1.29.

## What is fixed

The same flaw exists in five classes. All of them are patched with Mixins:

| Feature | Class |
| --- | --- |
| Frogport | `FrogportBlockEntity` |
| Packages on chain conveyors | `ChainConveyorPackage` |
| Brass tunnel | `BrassTunnelBlockEntity` |
| Schematicannon, missing item | `SchematicannonBlockEntity` |
| Schematicannon, launched item | `LaunchedItem` |

## Installation

- Requires Minecraft 26.3, NeoForge and Create: Adapted 1.31.
- Back up your world.
- Put the jar in `mods`, next to Create: Adapted, on the server **and** on every client.

The first time each patched feature is used, the log shows a line starting with `Fix active:`. If it never appears, the fix does not apply to your version of Create: Adapted.

The fix prevents new crashes. It cannot restore Frogport data already lost in earlier ones.

## Building

With JDK 25 and Gradle, put the Create: Adapted jar in `libs/`, then run `gradle build`.

## Credits and license

Create: Adapted is developed by AlexSensey / BugsGify, and Create by The Create Team. This project is not affiliated
with either of them and includes none of their code or assets. Please do not report issues caused by this fix to them.

Licensed under the [MIT License](LICENSE).
