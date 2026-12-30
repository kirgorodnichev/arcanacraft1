# Arcana Wands — Forge 1.20.1

Vanilla-style magic wand mod prototype for Minecraft Forge 1.20.1.

## Requirements
- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.x for 1.20.1
- Java JDK 17
- Gradle (or a Gradle wrapper)

## Build the mod JAR
1. Extract this ZIP.
2. Install JDK 17.
3. Open a terminal in the extracted `ArcanaWands-Forge-1.20.1` folder.
4. Run `gradle build` (Windows: `gradle.bat build` if Gradle is installed).
5. Find the JAR in `build/libs/ArcanaWands-1.0.0.jar`.
6. Copy that JAR into `.minecraft/mods` in the Forge 1.20.1 game directory.
7. Launch the Forge 1.20.1 profile.

If Gradle is not installed, generate a wrapper with `gradle wrapper`, then use `./gradlew build` (Windows: `gradlew.bat build`).

## Controls
- Right-click with a wand: cast the currently selected spell.
- Shift + right-click: cycle spell selection.
- The selected spell is shown in the action bar.

## Crafting
- Magic Dust: Amethyst Shard + Glowstone Dust -> 2 Magic Dust.
- Wand: Stick + Magic Dust.
- Enhanced Wand: Wand + Blaze Rod + Magic Dust.
- Ancient Wand: Enhanced Wand + Ender Pearl + Amethyst + Magic Dust.
- Spell Scroll: Paper + Ink Sac + Magic Dust -> 2 scrolls.
- Elder Wand: Ancient Wand + Nether Stars + Dragon Breath + Ancient Debris + Echo Shard + Magic Dust.

## Dungeon loot
Magic Dust and Spell Scroll have a chance to appear in vanilla structure chests:
simple dungeons, abandoned mineshafts, stronghold corridors/libraries, woodland mansions, ancient cities, bastion treasure chests and buried treasure.

## Textures
Small 16x16 pixel-art item textures and item model JSON files are included for all six items.

## Important implementation status
This is a source project, not a precompiled JAR. The recipes, item models/textures and dungeon chest loot injection are included in this update.
The prototype's scroll is currently a generic item; it does not yet store/select a named spell. The wand cycles a built-in spell list. Undead spellcaster mobs, natural ore generation, a proper wand GUI, spell-specific scroll recipes, and final balancing remain to be implemented.

## Safety / world protection
Ruina Recta is a destructive spell. Test it in a backup world. The current prototype intentionally excludes bedrock, portals, command blocks and reinforced deepslate, but server protection plugins and region claims need separate compatibility testing.
