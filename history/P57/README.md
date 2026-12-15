# SoniCraft Legacy P57 for Forge 1.12.2

Back up your world. Replace the old JAR on both sides. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. InkySonic is not needed at runtime.

## Changes

- Egg Pawns and Bunny Pawns now use a dedicated EggGunProjectile constructor, the original animated six-frame badnik_bullet sprite and firing sound. Eggrobo uses its own projectile. Pickaxe miners fight in melee.
- All 36 Shot entries in the P55 table have sprites or meshes. Updated impact effects, shooter persistence, several bosses, E-series robots, Silver, Espio and super forms.
- In the Cyclone, hold jump to rise and attack to fire. Release jump to descend.
- Feed Chao fruit or neo palm fruit to a regular Chao. Its owner can use dyes, headwear and jewels. Light blue restores the base color. Shears remove headwear, then jewelry, then dye. Sneak and interact with an empty hand to toggle waiting.
- Added alternative spawn locations for Chopper and Orbinaut Unidasu in place of test_zone. Added segmented Caterkiller in Marble and Scrap Brain and Blue Blobs and Blue Booster in Chemical Plant. The hero marker checks for existing companions.
- For a manual test, summon egg_pawn and egg_pawn_bunny separately in survival at 8–12 blocks. Check hitboxes with F3+B and reload textures with F3+T. Test Cyclone controls in multiplayer and reload the world with a decorated Chao.

## Scope and build

The automated tests cover resources, bytecode, references and selected logic. No live Minecraft run was performed. The reported P56 visual issue was not reproduced in game. The 256 matching identifiers include technical entities. Hero forms, boss scenes, vehicles, devices and some spawn paths remain partial. Five original biome IDs lack direct matches. See audit/ and P57-tests.txt.

The p57 directory contains cumulative changes from P50 through P57. The build applies them to the bundled P49 binary. Some earlier classes remain binary only. Use absolute paths from the archive root, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 and dependencies, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. Only the optional last command needs the original JAR. See LICENSE.MD and NOTICE-P57.txt.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p57/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P57.jar"
bash p57/test.sh "$PWD/P57.jar" "$CP" "$MC"
python3 p57/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P57.jar
```
