# SoniCraft Legacy P51 for Forge 1.12.2

Port of SoniCraft 1.10.1 by EnderPreston. See LICENSE.MD for CC BY-NC 3.0 attribution and README_RU.md for Russian.

Back up the world and replace P50 with P51. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. AR2 and HBM integrations are optional.

## Chao Black Market

The Chao Garden marker creates a dedicated trader. Interacting with a matching P50 villager upgrades it after checking its name, disabled AI and offers. Existing gardens without a trader are not repopulated. For testing use /summon sonicraft:black_market_chao.

Put gold rings into the right-hand slot. Prices in rings are Chao egg 35, pumpkin 5, skull 15, red Chao fruit 15, flower pot 10, oak log 5, apple 5, bucket 15, melon 5, name tag 45, speed shoes 64 and hammer 64. Closing the shop returns unused rings. Meeting the trader awards a standalone advancement and 1 XP.

## Companions

* Right-click a friend with a drinkable water breathing potion. Survival players get the bottle back. Followers dive with you and start rising with at least eight seconds left, allowing more time at depth. Lateral opening checks extend five blocks. Flooded mazes remain dangerous.
* Equip each Advanced Rocketry Reworked spacesuit piece by right-clicking. Replacements return the previous piece. Sneak and right-click with an empty main hand to remove one piece at a time, helmet first. Use a full suit with oxygen in the chest piece. AR2 handles protection and air consumption. Equipped parts render in unbreathable atmospheres using a height-scaled biped model. Heads, ears and tails may clip.
* Under radiation exposure, hold yields to medicine and shelter when Rad-X is absent, expires within ten seconds or the current dose rate would reach 200 rad in a minute. Companions attempt to return once safe. In the absence of shelter they seek lower exposure or their friend.
* On approach to iron and supported HBM doors a temporary invisible directional signal uses a free air cell adjacent to the door. It lasts 55 ticks for iron doors or 180 ticks for HBM. Requires mobGriefing. HBM retains lock checks. No keypad access or remote panel operation. Complex airlocks may still defeat pathfinding.

## Building

The P51 source includes P50 changes. The build reapplies both in one pass against the exact P49 binary. Earlier available sources and P50 notes are in history. Some early classes remain binary only. Use JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 and dependencies, ASM 9.8 with commons, tree and analysis. Supply absolute paths. Compile-only GeckoLib stubs are excluded from the JAR.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p51/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P51.jar"
bash p51/test.sh "$PWD/P51.jar" "$CP" "$MC"
```

Automated checks cover resources, bytecode, prices, dose and surfacing thresholds and structure candidates. Minecraft was not launched. Test trade persistence and ring refunds, diving, suit oxygen, doors and post evacuation on a copy of your world.
