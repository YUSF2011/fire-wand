# Magic Fire Wand (Fabric, Minecraft 26.3)

A 3D fire wand. All the fire is custom 3D geometry; the mod spawns no Minecraft particles.

## Build

1. Install **JDK 25**.
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`). The first run downloads Minecraft and takes a while.
3. Copy `build/libs/firewand-1.0.0.jar` into your `mods` folder, along with Fabric API (0.170.0+26.3). Needs Fabric Loader 0.20.1 or newer.

To test without installing: `./gradlew runClient`.
If you get "permission denied" on macOS/Linux: `chmod +x gradlew`.

## Play

- Get it: Creative "Combat" tab, `/give @s firewand:fire_wand`, or craft it diagonally
  (gold ingot bottom-left, blaze rod middle, fire charge top-right).
- Tap right-click for a quick bolt. Hold for 1 second for a full-power fireball.
- No durability and no block damage.

## The 3D animations

| When | What you see |
| --- | --- |
| Idle | Floating tumbling flame, rising fire cubes, orbiting embers |
| Charging | Flame grows, energy rings gather, you aim the wand |
| Casting | Wand jabs forward and swings back, with a widening fire ring |
| Flying | Spinning fireball with a comet tail |
| Impact | Flash, shockwave ring, tumbling embers, rising flames |

## Where to change things

- Damage and blast radius: `FireOrb.detonate`
- Cooldown and charge time: `FireWandItem`
- Flame look: `WandFlameRenderer`
- Wand shape and poses: `assets/firewand/models/item/`

## Notes

- Vanilla behaviour still applies: mobs puff smoke when they die, and burning mobs show the flat fire overlay.
  Delete the `igniteForSeconds` line in `FireOrb` if you don't want mobs to burn.
- The `particle` entry in the model JSON is only a texture slot the game expects. It spawns nothing.
