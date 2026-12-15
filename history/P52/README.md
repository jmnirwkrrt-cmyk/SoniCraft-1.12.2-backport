# SoniCraft Legacy P52 · Forge 1.12.2

Port of SoniCraft 1.10.1 by EnderPreston. See LICENSE.MD for CC BY-NC 3.0 and README_RU.md for Russian. Back up the world and replace the old JAR on both sides. Requires Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. WarpDrive and Advanced Rocketry Reworked are optional.

## Playing

- Collect seven distinct Chaos Emeralds for three shards. Surround a shard with eight gold blocks twice to craft 16 super gold blocks. Place the last shard at top left and flint at bottom right in a 2×2 grid for the igniter. Build a vertical super gold frame with a minimum 2×3 opening on Mobius. Only Mobius allows ignition. Keep the automatic return portal on Angel Island. Old Overworld destinations now lead to Mobius. The island is a Forge dimension without its own AR2 planet registration.
- Explore fresh chunks for Hidden Palace and lava pools in Lava Reef, scorched Hydrocity in the burnt jungle and Big Arms in Launch Base. Clamer, Orbinaut, Star Pointer and Orbinaut Mk II use simplified AI and monster spawn rules in Carnival Night, Star Light, Ice Cap and Launch Base respectively.
- Middle-click a friendly Tails with flight enabled and clear headroom. Expect up to nine blocks of lift, 2.5 seconds of hovering, a slow descent and a five-second cooldown. Fourteen Mobians have individual action bar lines for injury, radiation, air, enemies, rescue and quiet moments.
- Right-click a friend with each WarpDrive or AR2 suit piece. For AR2 vacuum and oxygen-deficient atmospheres, a full WarpDrive suit also needs a filled WarpDrive air container in the companion's off hand. Give it the same way. Sneak and right-click empty-handed to retrieve the container first, then individual pieces. WarpDrive itself handles NPC breathing via the helmet. Other extreme atmospheres are outside this bridge. Suit rendering is approximate.

## Building

The cumulative P50–P52 sources apply to the bundled P49 binary. Older available code and notes are in history. Some early classes remain binary only. Use absolute paths from the extracted root, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 with dependencies, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. The final optional audit command needs the original mod.

Static tests only. Minecraft was not launched. Check portal round trips, flight near ceilings, air depletion and equipment retrieval on a world copy. See audit for entity, template and structure comparisons.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p52/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P52.jar"
bash p52/test.sh "$PWD/P52.jar" "$CP" "$MC"
python3 p52/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P52.jar
```
