# SoniCraft Legacy P55 · Villages of Mobius

Back up your world and replace the old JAR on both client and server. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 version 3.0.31. Sonic Over Villagers, OptiFine, Recurrent Complex, TMD and Helpful Villagers are not required for villages.

## Settlements

Explore fresh chunks on Mobius in Green Hill, Emerald Hill, Neo Green Hill, Seaside Hill and Mushroom Hill. One candidate per 24 × 24 chunk region is checked for terrain, biomes, water, loaded neighbors and obstructions. Stay at least 36 blocks from pending sites. On Mobius, operators can use `/sonitown` to locate the nearest recorded well. It will not generate unexplored chunks.

The five supplied RCST plans provide the well, hall, large house and two small house designs. Each layout includes four small homes, a vanilla-style library and smithy, two fields, roads, glowstone lamps and vanilla torches. Stone and wood are mapped to SoniCraft equivalents. Vanilla wooden doors enable village detection. The port skips foreign gases, container contents, signs and banners.

## Residents

Up to six villagers use the vanilla 1.12.2 villager class, five professions, farming, trading, doors and breeding. Children use the Mobian villager class. The model and two skins come from Sonic Over Villagers. Profession layers were identical, so 3D headgear and glasses distinguish jobs. Villager sound pitch is multiplied by 1.23. Seven offers from a pool of 18 SoniCraft foods precede normal trades. Friendly E-102 Gamma replaces naturally created iron golems in the settlement. A replacement can spawn 1200 ticks after death while residents remain and the area is loaded. Player-built golems are unaffected.

Use `/summon sonicraft:mobian_villager` and `/summon sonicraft:gamma_guard` for isolated tests. Only village-created guards respawn. No Vanilla the Rabbit model was identified in the three checked mods, so Vanilla and Cream's special home is omitted.

## Entity coverage and verification

All 256 original entity IDs have static matches, with 139 new registrations and 87 model and skin associations. Right-click a Chao egg to hatch it and give a Chao fruit to heal and follow. Ten craftable vehicles use W/S and view direction. Sneak-right-click an empty craftable vehicle with an empty hand to pick it up.

Full behavior parity remains incomplete. Some forms, projectiles, vehicles, animations, Chao development, technical markers and boss sequences have shared or partial behavior. Some entries are available through commands without all of their original triggers. See audit/p55.tsv and the audit report. Resource, registration, model, door pair, region selection, bytecode, linkage and policy tests ran. Minecraft itself was not launched. Visuals, trading, generation, compatibility and respawns still require in-game checks.

## Build

p55 contains cumulative P50–P55 changes and converted resources. The build patches the bundled P49 binary. Some earlier classes remain binary-only. Use absolute paths from the archive root, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 with commons, tree and analysis. Only the optional last command needs the original JAR. See LICENSE.MD and NOTICE-P55.txt.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p55/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P55.jar"
bash p55/test.sh "$PWD/P55.jar" "$CP" "$MC"
python3 p55/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P55.jar
```
