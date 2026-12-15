# SoniCraft Legacy P54 · Forge 1.12.2

Back up the world and replace the old mod on both client and server. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. Look for new structures in fresh chunks. P54 does not retrofit old garages or buried labyrinths.

## Controls

- Middle-click Rouge to open the trading screen. Emeralds are the default currency. Hold a valid gem when opening the shop to change the currency. Each offer costs one to four gems. Tossed gems still grant experience. Cookies work for friendship only.
- Middle-click a friendly Tails with room overhead. Steer with WASD relative to your view during ascent, hover and descent. The rider hangs below Tails. Dismounting in midair can cause a fall.
- Right-click with an empty hand to cycle orders. All 18 friends have individual replies for the four orders and refusing hugs. Named lines share a queue.
- Right-click an injured Mobian with Rough Tweaks medicine in the main hand. One interaction applies one dose. The adapter reads healing amount, extra effect, durability, cooldown and returned container for version 0.2.4.
- Right-click the nine-block workshop door to open it. Click the raised handle to close an unobstructed doorway.
- Right-click a Hornet Van to ride it. Use W/S and look to turn. Vehicle behavior is simplified.

## Friendship

Existing favorites remain available. Try steak for Shadow, Sonic and Infinite, cookies for Tails, Charmy and Rouge, apples for Amy, Silver, Blaze, Lanolin, Tangle and Sally, raw or cooked mutton for Whisper, melon slices for Knuckles and Espio, cooked chicken for Vector, carrots for Cream and raw fish for Big. Befriending may require several attempts.

Whisper uses wolf sounds and may howl under a clear night sky, especially during a full moon. She equips the TechGuns Tesla Gun when available and retains a ranged fallback. Lanolin uses sheep sounds. Each has a one-in-three chance to attempt an early release during a Carry On pickup. Tangle may pick up her friend for 35 ticks. Half of Mobius spawn rolls select among the four monitorless characters, the other half select among all 18. WarpDrive and Advanced Rocketry suit support remains in place. These integrations are optional.

## World generation

The generated catalog now includes all 44 feature templates and all 36 site roots. Keep structures.naturalSourceFeatures enabled for additional features. Robotropolis uses the Scrap Brain track, Neo Green Hill uses Green Hill, Eggman Land uses Chemical Plant and Castle Eggman uses Marble. Four InkySonic PLUS templates use adapted palettes. The separate SoniCraft Plus mod is not included.

Seaside Hill gains a three-section track, palm and small island. Studiopolis has standalone garages and popcorn shops with 38 bouncing kernels. Both garage templates have van markers. Small Scrap Brain factories use the second lowest valid terrain sample and reject slopes over seven blocks. The labyrinth entrance now includes the central chamber and three side connectors. Cannons center players at launch. Clapperboard spring states cover both compression values and all six directions.

The resource checks, bytecode checks, grid and policy tests ran without launching Minecraft. Test flight, mod interactions, trading and terrain in game. The audit compares identifiers and files. Some original entities and behaviors remain unported.

## Building

The p54 directory includes cumulative changes from P50 through P54 and converted resources. The build patches the bundled P49 binary. Some earlier classes remain available only in binary form. Run from the archive root using absolute paths, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 and dependencies, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. Only the optional final audit needs the original JAR. See LICENSE.MD and NOTICE-P54.txt.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p54/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P54.jar"
bash p54/test.sh "$PWD/P54.jar" "$CP" "$MC"
python3 p54/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P54.jar
```
