# Power of Michael (Forge 1.20.1)

## Build
1. Install JDK 17.
2. Get the Gradle wrapper (this zip doesn't include it):
   - Download the Forge 1.20.1 MDK (47.2.0 or newer 47.x) from https://files.minecraftforge.net/
   - Copy `gradlew`, `gradlew.bat` and the `gradle/` folder from the MDK into this project folder.
3. Run:  `./gradlew build`   (Windows: `gradlew.bat build`)
4. The mod is at `build/libs/michael_power-1.20.1-1.0.0.jar` -> put it in `.minecraft/mods/`.

Test run: `./gradlew runClient`

## Powers (Sword of Michael, in the "Power of Michael" creative tab)
- Hold in either hand: flight, no fall damage, Strength II, Resistance, Fire Resistance, Regeneration
- Hit: sets target on fire; +8 magic damage to undead
- Right-click: Holy Smite - lightning + fire + 30 damage on all hostile mobs within 14 blocks (10s cooldown)
- Unbreakable, fireproof
