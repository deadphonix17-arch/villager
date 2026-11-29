# Villager Pickup (Fabric 1.21.11)

Sneak + right-click a villager -> it becomes a "Picked Villager" item (profession, level, XP,
trades, name, inventory, baby/adult all kept). Right-click a block with the item to place it back.
Bed / workstation / meeting-point claims are released on pickup so other villagers can use them.

No farm blocks, no commands, no config. Needs the mod on both client and server (it adds an item).

## Build
1. Install JDK 21 and Gradle 9.2+ (or copy these files into Fabric's template project).
2. In this folder: `gradle wrapper` (once), then `./gradlew build`
3. The jar is in `build/libs/villagerpickup-1.0.0.jar` (not the `-sources` one).
Requires Fabric Loader 0.18.1+ and Fabric API for 1.21.11.
