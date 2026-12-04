# Jumanji Android — Technical Roadmap

## Product objective

Deliver a playable Android adaptation of the JumanjiUE game design while keeping mobile performance, touch ergonomics, offline play and data integrity as first-class requirements.

## Design inheritance

| JumanjiUE system | Android milestone |
|---|---|
| Nine Great Spirits | Character selection and stable Spirit IDs |
| Emerald Jungle ten-region atlas | Mobile world atlas |
| Living Board objectives | Rune / trial objective state |
| Player profile progression | Local save schema, then account sync |
| GAS ability slots | Touch ability bar and cooldown model |
| Traversal links | Contextual mobile interaction |
| Encounter recovery | Later online-session recovery |

## Milestone A — playable 2D slice

- Native Android Activity and Canvas renderer.
- Landscape layout, multi-touch joystick and contextual action.
- Nine character identities, five rune objectives, XP and levels.
- Local save and unit tests.

Acceptance: app opens offline, movement is responsive, objectives can be completed once, progression survives process restart, and tests pass.

## Milestone B — world systems

- Region-specific collision and navigation.
- Region entry events and discovery tracking.
- Environmental trials inspired by the nine elemental themes.
- Inventory and collectible definitions.
- Settings: touch scale, contrast, reduced motion and audio.

## Milestone C — shared content contract

Create a versioned JSON schema for:
- SpiritId and ability IDs;
- RegionId and landmark IDs;
- QuestId, ObjectiveId and RewardId;
- profile version and migration rules.

The Android app must reject unknown schema versions safely and never trust client-submitted reward or progression values.

## Milestone D — 3D client evaluation

JumanjiUE is an Unreal Engine 5.8 C++ project. Evaluate Android packaging as a separate production target. Preserve authoritative gameplay rules on the server for any multiplayer mode. The Canvas prototype is not a substitute for the Unreal renderer, skeletal meshes, animation blueprints, Niagara effects or World Partition.

## Device performance targets

Initial profiling targets, not measured claims:
- stable 60 FPS on supported mid/high-tier devices;
- frame-time budget near 16.7 ms;
- bounded object counts and no per-frame allocations in hot rendering paths;
- no network requirement for the initial chapter;
- graceful pause/resume and local save.

Measure on REDMAGIC 7 (Android 13) before making a performance or compatibility claim.
