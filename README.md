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

## Build without installing anything (GitHub Actions)
Upload this project to a new GitHub repo -> Actions tab -> "Build mod" -> Run workflow.
When it finishes, download the `michael_power-jar` artifact (contains the .jar).

## Skills (hold R to open the wheel, release/click to choose, right-click to cast)
1. Holy Smite - lightning on all hostile mobs nearby (10s)
2. Celestial Dash - angel-wing dash that damages enemies in the path (3s)
3. Flame Nova - expanding holy-fire shockwave, knockback (8s)
4. Aegis of Heaven - golden barrier: absorption/resistance/regen, heals nearby players (20s)
5. Pillar of Light - column of light where you look, damages and launches enemies (12s)
The key can be changed in Options > Controls > Power of Michael.
