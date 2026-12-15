# SoniCraft Legacy P49 — Angel Island

Unofficial modified backport of SoniCraft 1.10.1 by EnderPreston, for Forge
1.12.2. Based on P48. Replace the old mod JAR; do not install both versions.
Requires Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31.
Russian documentation: README_RU.md. License/attribution: LICENSE.MD.

## Changes

A dedicated Angel Island dimension (default ID 1124) uses the source nine-biome
palette. Five newly registered zones are Scorched Angel Island Jungle,
Marble Garden, Carnival Night, Launch Base and Lava Reef. Existing island
jungle, Ice Cap, Mushroom Hill and Sandopolis complete the palette.
Includes five original music tracks, two missing Marble Garden surface blocks,
and adapted spawn assignments for existing badniks; no new badnik types in P49.

Ten source features are enabled: scorched boulder/fire, Carnival Night building,
two Launch Base buildings/two poles, Lava Reef mountain, two Marble Garden poles.
Source offsets, rarity and ground restrictions are retained; every SoniCraft
block in their placed palettes is registered.

Island biomes remain excluded from Overworld. Mobius's palette, existing biome
size settings and P47/P48 arena limits are preserved. Existing chunks are not
rebuilt. Angel Island is not separately mapped to an Advanced Rocketry planet.

## Access and return

Collect all seven distinct Chaos Emeralds across the collection/inventory to
receive three Master Emerald Shards once. The server checks every five seconds;
Chaos Emeralds are not consumed. The reward flag survives death/relogin. This
unlock is an adaptation to the backport's current progression system.

The source recipes are retained: eight gold blocks around one shard yield eight
Super Gold Blocks; a shard in the upper-left and flint in the lower-right of a
2x2 grid craft Flint and Emerald Shard. Use two shards to craft 16 frame blocks
and the third to craft the igniter. Build a vertical Nether-style Super Gold
frame with a minimum 2x3 interior (corners optional), then ignite it.

Entry works from Overworld or Mobius. The destination gets a return portal;
return uses the saved source dimension and portal position. Mounted players
cannot travel. The exit is prepared before transfer and must be safe; existing
builds are not carved away. Breaking the frame invalidates the portal.

`dimensions.angelIslandId` configures the island ID. An occupied ID causes an
explicit registration failure; choose a free ID before the first visit.
Existing Mobius IDs are unchanged. P48's old-Mobius migration remains separate.

## Limits

Terrain is a 1.12 adaptation: thematic regions, Chaostone base rock and no ocean
water, matching the source dimension's air-fluid setting. It does not reproduce
the exact 1.20.1 noise router or a finite floating island. Vanilla lakes and
dungeons are disabled. Spawn assignments and AI are adapted. Sky Sanctuary,
Super Emerald progression and remaining island mechanisms are unfinished.
Multi-piece objects outside the ten listed templates are not claimed complete.

## Verification and build

Java 8 compilation, bytecode/method-reference checks, JSON/NBT/ZIP checks,
complete structure block palettes, music/textures, production portal-frame
algorithm tests on both axes/min-max bounds/broken frames/obstructions, and
real GeckoLib loading of all 54 geometry and 54 animation files. Full Minecraft
travel, terrain, multiplayer and AR-modpack testing is still required.

This incremental source package contains `p49/` and the exact `baseline/P48.jar`,
not a flattened Gradle project. Earlier source history is in the separate
SoniCraft_P48_SOURCE.zip; source records embedded in P48 are also extracted to
`embedded-source/`.

```sh
bash p49/BUILD.sh baseline/P48.jar /path/forge-mcp.jar /path/geckolib.jar /path/MCP-to-SRG.tsrg '/path/deps/*' output/P49.jar
```

Use JDK 8, Python 3.10+, a mapped Forge development JAR, ASM/asm-tree, Gson,
Guava, Netty, LWJGL, Vecmath, Log4j, Commons IO/Lang and Fastutil. Modified
resources are supplied. Rerunning assets.py requires the original SoniCraft
1.10.1 JAR and remapped P48 base-mcp.jar at the paths documented in that script.
