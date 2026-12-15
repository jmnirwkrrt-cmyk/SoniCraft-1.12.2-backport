# SoniCraft Legacy P53 · Minecraft Forge 1.12.2

Back up your world. Replace the old JAR on both sides. Use Java 8, Forge 14.23.5.x and GeckoLib Forge 1.12.2 3.0.31. InkySonic is not needed at runtime. TechGuns, Railcraft, Carry On, Reap, Tough As Nails, AR2 and WarpDrive are optional. See README_RU.md for Russian and history/P52 for earlier controls.

## Playing

- Find Lanolin, Whisper, Tangle and Sally in the wild. They have no monitors. Use apples except for Whisper, who likes raw or cooked mutton and prefers ranged combat. Lanolin and Whisper may resist pickup. Tangle can initiate a hug and has no hug reward cooldown.
- A friendly Shadow accepts TechGuns equipment on right-click and picks up upgrades. Ranking uses base damage divided by fire interval. The NPC firing API requires no player ammo. He uses it against flyers, groups of three or more, or after losing ground for about three seconds. His first pickup line is fixed across languages. After three in-game days without a hug he can safely nudge a friend for half a heart. He refuses hugs in sight of another Mobian within 20 blocks unless the player is invisible.
- Middle-click Rouge with a gem to barter. Registered prizes use the original weights and quantities. Toss gems with Q to earn 5–10 experience levels each. Right-click remains available for commands and friendship.
- Following companions use free seats and dismount with the player. Railcraft uses linked rideable carts. Custom seat APIs may need separate support.
- Cure Possessed Amy, Sonic.exe and Tails.exe with Weakness and a regular golden apple. Wait three to five minutes. Amy uses the actual InkySonicRP Possessed Amy assets. Tails uses Soul Tails from PLUS.
- Explore fresh Mobius chunks for Neo Green Hill, Castle Eggman, Eggman Land and Robotropolis. Each zone has its own structures and a temperature of 0.675. Industrial areas have 14 E-series robots. SWAT Bots spawn naturally only in Scrap Brain.
- Egg Drillster, Mephiles, Eggman Boss and Neo Metal Sonic can appear at the new structures. Mecha Sonic appears above Marble Garden. Mecha and Neo have second forms. Use `/soniboss list` to see the roster. Fights, some visuals, projectiles, structure decorations and loot are adapted. See the audit for incomplete entity coverage.
- Sneak and right-click a qualifying damaged Badnik at half health or less with four scrap to make a pet. Empty hand toggles waiting, scrap heals. Craft the Totem of Guidance using the original recipe with Badnik scrap replacing netherite scrap. Right-click to call Tikal for 30 seconds. With Reap installed, cut a leafy tree at its base with a configured tool without sneaking.

## Build and verification

The p53 directory contains cumulative changes from P50 through P53, including converted resources. The build applies them to the bundled P49 binary. Some earlier classes remain binary only. Use absolute paths from the archive root, JDK 25 targeting Java 8, Python 3.10+, MCP-named Forge 1.12.2 and dependencies, Netty 4.1, LWJGL 2.9.3 and ASM 9.8 including commons, tree and analysis. Only the optional last command needs the original JAR. See LICENSE.MD and NOTICE-P53.txt.

Resource, bytecode, grid and policy tests were run. Minecraft was not launched. Verify equipment persistence, train seats, curing and world generation in a test world.
```bash
MC=/path/to/recompiled_minecraft-1.12.2.jar
CP="$MC:/path/to/dependencies/*:/path/to/asm/*"
bash p53/build.sh "$PWD/baseline/P49.jar" "$CP" "$PWD/P53.jar"
bash p53/test.sh "$PWD/P53.jar" "$CP" "$MC"
python3 p53/tools/audit.py /path/to/sonicraft-1.10.1-forge-1.20.1.jar P53.jar
```
