# TS Floating Base: functional specification

This specification describes TS Floating Base completely enough to rebuild it from nothing: what it does, every number, every text, and the exact shape and colours of its art. It describes the mod as of version 1.0.0-26.3 (commit `15f7a05`).

TS Floating Base is a NeoForge mod for Minecraft 26.3. It adds one vehicle, the **floating base**: a double-decker cat bus that floats on water, dives under it, and flies on electricity made from fuel. It carries 5 players and 4 mobs, stores items, and fires rockets shaped like a cat's paw.

## Chapters

| Chapter | Covers | Requirements |
|---|---|---|
| [1. Platform](01-platform.md) | Versions, build, dependencies, IDs, registration, data generation | `PLT` |
| [2. Items and progression](02-items.md) | The six items, recipes, advancements, placing and shrinking a base, tickets | `ITM` |
| [3. The base](03-base.md) | Size, movement, electricity, fuel warnings, damage, saving | `VEH` |
| [4. Passengers](04-passengers.md) | Seats, mobs and shrinking them, safety, getting off | `PAS` |
| [5. Rockets](05-rockets.md) | Firing rules, flight, explosion, trail | `RKT` |
| [6. Panel and storage](06-panel.md) | Chests, control panel, hoppers, network messages | `PNL` |
| [7. Client](07-client.md) | Keys, Sneak, auto-landing, aiming, immersive view, rendering | `CLI` |
| [8. Settings and texts](08-settings-and-texts.md) | Config file, every translation | `CFG` |
| [9. Art](09-art.md) | Models, textures, icons, wireframe | none; tables |
| [10. Rebuild plan and acceptance tests](10-rebuild-and-tests.md) | Build order and checks | `AT` |

The mod works without this separate part:

| Part | Covers | Requirements |
|---|---|---|
| [Bot plugin](bot.md) | The `bot` folder, which lets bots of mc-ts-bot use the mod | `BOT`, `BT` |

## How to use it

1. Follow the build order in [chapter 10](10-rebuild-and-tests.md#build-order). Each step names the chapters it needs.
2. Treat every numbered requirement (such as `VEH-12`) as binding. Text marked **Why** gives the reason, so you can tell a deliberate choice from an accident.
3. Finish with the acceptance tests. Each one names the requirements it checks.

Class names are not part of the specification, except where a chapter says so. How the current code meets the specification is described in the [detailed design](../detailed-design/design.md). The [user manual](../user-manual/user-manual.md) describes the same behaviour for players. If this specification and the code disagree, find out which is wrong before changing either.

## Conventions

- **Units:** distances are in blocks and times in ticks (20 ticks = 1 second), unless stated otherwise. Model sizes are in pixels (px), 16 to a block.
- **Offsets on the base** are written (forward, up, side), measured from the middle of the base's bottom and turned with the base's yaw. "Side" is positive to the base's right.
- **Model coordinates** are different: x sideways, y *down* with the ground at y = 24, and the front facing −z. To convert: forward = −z ÷ 16, up = (24 − y) ÷ 16, side = −x ÷ 16.
- **Overlay message** means the line above the hotbar. All messages are translated texts, listed in [chapter 8](08-settings-and-texts.md).
- **Server** and **client** say where something runs. In single player both are in the same program, but the split still applies.

## Terms

| Term | Meaning |
|---|---|
| Base, floating base, FB | The vehicle, entity `ts:fb` |
| Driver | The first passenger, if that passenger is a player |
| Window seat | Any player seat except the driver's |
| Mob | Any living entity that isn't a player |
| Electricity | The base's stored energy, a number that isn't capped |
| Fuel chest, rocket chest, misc chest | The three chests that belong to a base |
| Player's chests | Chests 1 to 9, which belong to each player and open from any base |
| Panel | The control panel screen |
| Firing line | The line a shooter was looking along when they fired |
| ts-common | The library mod that supplies the TS tabs (mod ID `ts_common`) |
