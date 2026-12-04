# JUMANJI 2.114.0 — Android Edition

Native Android game prototype based on the gameplay architecture and world design in [JumanjiUE](https://github.com/erykjuraszczyk-ui/JumanjiUE).

## Current build

- Android application ID: `com.eryk.jumanji`
- Version: `2.114.0` (versionCode `211400`)
- Minimum Android: 8.0 / API 26
- Target / compile SDK: 35
- Kotlin + Android Canvas renderer; Java 17
- Landscape orientation and multi-touch controls
- Local save using SharedPreferences
- No network permission, account requirement, analytics SDK or external runtime dependency

## Playable vertical slice

The first Android milestone is a lightweight 2D top-down exploration prototype. It includes:
- a 5 × 2 atlas of ten named regions;
- all nine Great Spirits as selectable character identities;
- touch joystick and contextual action button;
- five rune objectives and chapter completion;
- energy, experience, levels and local persistence;
- a compact map overlay and HUD;
- persistent discovery of the ten world regions, with first-entry notifications;
- a fog-of-discovery style mini-map that distinguishes visited and unvisited regions;
- deterministic atlas coordinate rules covered by unit tests;
- nine distinct Spirit abilities with individual effects;
- Spirit Mastery progression (levels 1–10), earned through rune discoveries;
- locally persisted mastery for each Spirit and ability cost reductions as mastery grows;
- a four-quest Adventure Journal for region discovery, rune activation and Spirit ability use;
- one-time quest rewards (experience, energy and collectible items);
- a persistent inventory with validated item IDs and a 30-item capacity;
- an in-game journal and inventory overlay.

The 2D renderer is a deliberate mobile-first prototype, not a claim that the final UE5 3D game has been ported. The long-term 3D direction remains Unreal Engine 5.8, aligned with JumanjiUE.

## Build an APK

1. Install Android Studio with Android SDK Platform 35 and JDK 17.
2. Open this repository's root folder.
3. Allow Gradle sync to finish.
4. Run the `:app:testDebugUnitTest` task.
5. Build with **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Command line (with Gradle 8.9 installed):

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install on a connected Android device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Controls

- Hold and drag the left virtual stick to move.
- Tap **AKCJA** near a glowing rune to activate it.
- Tap the spirit panel in the top-right to cycle through the nine Great Spirits.
- Tap **MAPA** to show or hide the mini-map.
- Tap the center HUD journal label to open or close the Adventure Journal and Inventory.

## Source alignment

The mobile client adopts the stable design concepts from JumanjiUE:
- Great Spirit roster and elemental identity;
- Emerald Jungle and ten-region atlas;
- Living Board objective progression;
- exploration and player progression.

The Android prototype currently uses a local single-player rules implementation. It does not yet connect to the Unreal Dedicated Server, GAS runtime, multiplayer checkpoint service, or UE binary assets.

## Roadmap

1. Android vertical slice and device QA.
2. Add authored region layouts, collision, environmental puzzles and richer quest state. **World Evolution 2.112 adds region discovery and persistence.**
3. **Spirit Evolution 2.113** adds nine abilities, per-Spirit mastery progression and persistent mastery saves.
4. **Adventure Evolution 2.114** adds quest objectives, one-time rewards, inventory persistence and a journal overlay.
5. Add authored item pickups, quest chains, accessibility settings and audio.
6. Introduce a shared versioned content schema with JumanjiUE.
7. Evaluate Unreal Engine Android packaging for the 3D client and profile on REDMAGIC 7.

## License and assets

Original project code and names in this repository are maintained separately from third-party game catalogs. Do not copy commercial game assets, music, characters or other protected content into the project without appropriate rights.
