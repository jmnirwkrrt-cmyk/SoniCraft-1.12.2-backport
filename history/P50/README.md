# SoniCraft Legacy P50 for Minecraft Forge 1.12.2

Port of EnderPreston’s SoniCraft 1.10.1. See README_RU.md for Russian and LICENSE.MD for CC BY-NC 3.0 attribution.

Back up your world and replace the P49 JAR. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. HBM, Techguns, Tough As Nails and Death’s Door are optional.

## Companions

Right-click a friend with an empty main hand while standing to cycle through follow, roam, hold and guard. Existing companions retain their P49 follow flag. New orders and post coordinates persist in NBT.

* Hold keeps the companion in place under attack. It can assist within reach. Changing dimensions resets its post. Guards retaliate, engage nearby hostiles within 12 blocks and return after combat. Rescue and radiation responses take priority over guard duty.
* HBM WFE support uses a 200 rad sickness threshold. Friends seek RadAway for sickness and Rad-X for exposure. They consume one dose from accessible ordinary chests within 10 blocks, skipping locked, occupied and ungenerated loot chests. Separate server claim protections are not checked.
* Without treatment a sick friend seeks the owner in the same dimension. Exposed Mobians search for accessible roofs and walls within 12 horizontal blocks, preferring protective HBM blocks. Shelter recognition is approximate. HBM determines the actual dose.
* With Death’s Door 1.12.2 alpha, nearby friends or followers respond to DeathsDoor_onDeathsDoor by healing 6 HP at close range without consuming items. With Techguns a Mobian attempts to sidestep a visible non-owner’s line of sight within 32 blocks while the player holds an IGenericGun. Zoom is optional.
* In addition to existing natural spawns, every 600 ticks a loaded location 32–63 blocks from a player is considered. Attempt probabilities are 1/4 on Mobius, 1/12 in SoniCraft Overworld biomes and 1/40 elsewhere in the Overworld. These extra attempts respect naturalSpawns, doMobSpawning, light, collision checks and a local cap of three unbonded Mobians in a 96-block search area.

## Generation and gameplay

Explore new chunks. One candidate per 3×3 chunk cell selects among four Studiopolis buildings or three Scrap Brain buildings. Terrain and occupancy checks still apply. These buildings and Chao Garden can replace full OreDictionary ore blocks without tile entities below Y=60. Arena limits remain in effect.

Chao Garden uses 30-chunk spacing, down from 60, in Green Hill, Emerald Hill, Angel Island Jungle, Mushroom Hill and Marble Garden. Its existing black_market_chao marker now creates a stationary villager who trades rings for Chao fruit and eggs. The original model, GUI and exact stock remain pending.

Night Carnival switches propagate along loaded connected wireless blocks and reset after 100 ticks. Two chest tables, mobius_loot and angel_island_loot, replace empty monitors with eight functional choices. Previously generated inventories remain unchanged.

Tough As Nails uses Minecraft biome temperatures. Ice Cap and Press Garden use 0, Sandopolis and Mirage Saloon use 1.5 and the remaining 21 biomes use 0.675. Other temperature modifiers still apply.

## Build and test

This is an incremental source release. The archive includes P50 Java sources and build scripts, the exact P49 binary base and available earlier sources in history. Some early sources are missing. Use JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 with dependencies and ASM 9.8 including commons, tree and analysis. Supply absolute paths. The compile-only interface in stub is excluded from the mod.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p50/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P50.jar"
bash p50/test.sh "$PWD/P50.jar" "$CP" "$MC"
```

Tests check resources, bytecode, new class references and candidate selection across four seeds. In-game tests remain pending. On a world copy, check orders across reloads, guard return, medicine consumption, revival, market trades, switch activation and five-second reset.
