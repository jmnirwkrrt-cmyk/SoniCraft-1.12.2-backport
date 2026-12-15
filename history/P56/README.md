# SoniCraft Legacy P56 for Forge 1.12.2

Back up the world and replace the old JAR on both client and server. Explore new chunks for world generation changes. Existing intact animal capsules also accept right clicks and landing on the top button. The casing breaks away while the platform stays in place. The handler works without the core entity and checks for animals already present.

## Testing

- Use /sonistruct place animal_capsule_surface56 for a compact test or /sonistruct place animal_capsule for the original tall foundation.
- Use /sonifeatures for capsule generation statistics, or /sonifeatures babylongarden and /sonifeatures chao_garden for other templates. Statistics start in P56 and cover automatic small features in the current dimension. Enable structures.naturalSourceFeatures.
- Use /sonitown on Mobius for village statistics and the nearest pending site. Stay 40–60 blocks away while the area is loaded.

## Changes

Animal capsules have a 1/64 attempt rate across 19 source biomes. Up to eight local probes search for a clear spot. The surface template omits eleven buried foundation layers. Other new rules cover Carnival Night barrels, Spring Yard signs, Vision platforms and Sky Sanctuary fragments. InkySonic attempts are four times less frequent, with at most one chest per template. Added a smaller village fallback, nearby Freedom HQ attempts, improved Seaside, Chao Garden, Mega Mack, transport and Studiopolis interactions. Added block labels in both languages.

Named Mobians have doubled health, evasive movement, retreat and duplicate checks. Friendship records persist until death. A monitor creates a separate friendly companion without duplicating gear. Load old companions once to register them. Added village resident cuddling, use-key release handling, Tangle pickup, reluctant passengers and equipment rendering. The creative flight toggle must be off for Tangle.

Daytime badnik spawns are reduced. Egg Pawn miners can break eligible blocks when mobGriefing is enabled. The optional Mobius siege adapter follows the 1.12.x Hostile Worlds Invasions calendar, pauses forced return for eligible defenders and runs its own pawn waves. It depends on compatible HWI and CoroUtil members. Profiles, rewards and statistics are partial.

The resource, model, grid, bytecode and linkage tests passed. Capsule tests run the handler on test doubles with all three packaged layouts. Minecraft was not launched. Verify gameplay and optional mod compatibility in a test world. Some original entity and structure behaviors remain incomplete.

## Build

p56 includes cumulative P50–P56 changes and preconverted assets. The bundled P49 binary is required. Some older classes remain binary-only. Use absolute paths from the archive root, JDK 25 targeting Java 8, Python 3.10+, a mapped Forge 1.12.2 Minecraft JAR with MCP names, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. The original JAR is only needed for the final audit. See LICENSE.MD and NOTICE-P56.txt.

```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p56/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P56.jar"
bash p56/test.sh "$PWD/P56.jar" "$CP" "$MC"
python3 p56/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P56.jar
```
