# Pengu Client (Fabric, MC 1.21.11, works with Lunar Client)

- **K** (default) - open the Pengu weapon list (type a name or item id, press Add; X removes).
- **R** (default) - swap the first matching weapon in your inventory into your held slot
  (your axe goes to the weapon's old slot). Press again to swap back.
- Change both binds in Minecraft: Options > Controls > Key Binds > "Pengu Client".

Theme colour: `ACCENT` in `PenguTheme.java`.

## Getting the .jar
**Option A - GitHub (no setup):** push this folder to a new GitHub repo. The "Build Pengu Client jar"
action runs automatically; download `penguclient-jar` from the run's Artifacts. (Repo > Actions.)

**Option B - locally:** install JDK 21, copy `src/`, `build.gradle`, `gradle.properties`,
`settings.gradle` into the Fabric example mod template for 1.21.11 (fabricmc.net/develop/template),
then run `./gradlew build`. The jar is `build/libs/penguclient-1.0.0.jar` (not the `-sources` one).
If versions in gradle.properties are rejected, update them from fabricmc.net/develop.

## Lunar Client
Install the jar through Lunar's Fabric mod folder (Lunar launcher > your 1.21 profile > Mods >
open mods folder). Fabric API must also be installed there (download from modrinth.com/mod/fabric-api,
version for 1.21.11).
