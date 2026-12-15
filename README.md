# SoniCraft Legacy P59 · Forge 1.12.2 loading fix

Replace the previous JAR on both sides. No world or ID changes from P58. Explicit SRG overrides prevent javac visibility bridges from colliding with the monitor methods after remapping. The P49 cutout layer and collision callback were restored. P58 reproduced the JVM ClassFormatError. P59 passed class loading without initialization and method resolution for CharacterMonitor43 and a full archive member uniqueness scan. No live Forge client was run. The test environment lacks the full GeckoLib dependency for Render47.


Back up your world. Replace the old JAR on both sides. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. Check dimensions.nullSpaceId in sonicraft.cfg before visiting. Default 1125 must be free, identical on both sides and kept fixed after first use. Neither Mobius nor Angel Island changes ID.

## Survival route

Craft 16 rings from four gold nuggets in a diamond pattern. Craft a ring and flint diagonally and light a gold block portal. Visit Mobius above Peaceful difficulty with doMobLoot enabled. Defeat bosses for Special Stage Keys. Touch a signpost and wait until it stops spinning. Use keys in the main hand on the finished signpost for seven different colors. A further key grants 50 rings. The collection key defaults to K. The combined collection and inventory unlock a one-time award of three Master Emerald shards within 100 ticks. Keep them safe. Surround a shard with eight gold blocks twice for 16 super gold blocks. Combine the third shard with flint. Light the super gold frame on Mobius.

Use any Chaos Emerald in the main hand in air with all seven colors and 50 rings in your main inventory. Charge takes 40 ticks. Flight, speed, strength and resistance cost one ring every 20 ticks. Double jump to fly. Use again to cancel. Losing a color, exhausting your rings or disconnecting ends the effect. This adaptation omits the original player transformation model, fusion UI and Hyper form.

## Null Space

The supplied 1.10.1 Chemical Plant chest table contains the Phantom Ruby. P58 replaces the empty entry with its original weight of 2 out of 184. Previously filled chests remain unchanged. Sneak and use the ruby from the Overworld, Mobius or Angel Island to enter. Repeat to return. Use on an ordinary unmounted mob to transfer it. No PvP transfer. Set nullSpaceAccess to false to disable entry. Use in air inside to locate the closest Infinite spawn site, including defeated sites. Sneak with both hands empty for five seconds for emergency return.

The original infinite_boss template contains a single Infinite and air. The port places the boss using spacing 32, separation 22 and salt 205246591. The floor is permanently visible at Y 87. The prototype drops as a trophy. Outside this dimension hostile Infinite damage can cause a 12-second exile with automatic return and 30 seconds of immunity. Timings and emergency exit are port-specific. No AR planet registration.

Tests cover resources, recipes, JVM references, the actual packaged key and shard methods on test doubles, a simulated super form clock and 10,000 grid comparisons. No live client, dedicated server or end-to-end playthrough was performed. Original special stages, transient floor effects, some entities, scenes and biomes remain partial.

## Build

The p59 directory contains cumulative changes from P50 through P59 using the bundled P49 binary. Some earlier classes remain binary only. Use absolute paths from the archive root, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 and dependencies, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. Only the optional last command needs the original JAR. See LICENSE.MD and NOTICE-P59.txt.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p59/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P59.jar"
bash p59/test.sh "$PWD/P59.jar" "$CP" "$MC"
python3 p59/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P59.jar
```
