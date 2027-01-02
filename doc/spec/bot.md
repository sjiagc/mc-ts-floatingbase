# TS Floating Base: specification of the bot plugin

This describes the `bot` folder completely enough to generate it. The folder is the mod's plugin for [mc-ts-bot](https://github.com/sjiagc/mc-ts-bot/blob/HEAD/doc/spec/spec.md), which specifies the format in its chapters 2 and 5. How to use the plugin is in [its README](../../bot/README.md). The terms, and how the base itself works, are in the [mod's specification](spec.md).

**BOT-1.** The folder holds:

| File | Content |
|---|---|
| `README.md` | How to use the plugin |
| `plugin.json` | The data, BOT-2 |
| `actions.ts` | `bot.floatingBase`, except what the next two files do |
| `pilot.ts` | The movement of a base, BOT-12 to BOT-17. It knows nothing of the bot, only how to look up blocks |
| `panel.ts` | The control panel, BOT-26 to BOT-30 |
| `examples/commands.ts` | The example script, BOT-31 |
| `test/floating-base.ts` | The tests BT-2 to BT-6 |
| `package.json`, `tsconfig.json` | As [mc-ts-bot specifies](https://github.com/sjiagc/mc-ts-bot/blob/HEAD/doc/spec/02-mod-data.md#the-folder) |

## Data

**BOT-2.** `plugin.json`:

```json
{
  "id": "ts_floatingbase",
  "dependencies": ["ts_common"],
  "actions": "actions.ts",
  "resources": ["../src/main/resources", "../src/generated/resources"],
  "items": {
    "ts:fb": { "stackSize": 1 },
    "ts:fb_fuel": {},
    "ts:fb_rocket": {},
    "ts:fb_shrink_ray": { "stackSize": 1 },
    "ts:fb_sight": { "stackSize": 1 },
    "ts:fb_ticket": {}
  },
  "entities": {
    "ts:fb": { "width": 5.0, "height": 4.625, "data": ["electricity"] },
    "ts:fb_rocket": { "width": 0.45, "height": 0.45, "data": ["firing_direction", "firing_point"] }
  },
  "channels": {
    "version": "3",
    "serverbound": ["ts_floatingbase:open_panel", "ts_floatingbase:get_off", "ts_floatingbase:fire_rocket"]
  },
  "components": { "ts_floatingbase:stored_base": "nbt" },
  "menus": { "ts_floatingbase:panel": { "slots": 54 } }
}
```

The three messages have no content.

## Bases

**BOT-3.** `actions.ts` exports the name `floatingBase`, and adds its type to those of mc-ts-bot. Its object has the members below. All functions that wait for the server use `context.expect` of mc-ts-bot, so they fail after 3 seconds with the mod's message, if there was one. Those that need an item put it in the bot's hand first, and fail if the bot has none.

**BOT-4.** These tell about bases:

| Member | Value |
|---|---|
| `ridden` | The bot's vehicle if that's a `ts:fb`, or null |
| `driving` | Whether the bot is the first of the passengers of `ridden` |
| `nearest()` | The nearest `ts:fb`, or null |
| `electricity(base)` | The synced data `electricity`, or 0. Without `base`, of `ridden` |

**BOT-5.** These act on bases:

| Function | Item | Does | Has worked when |
|---|---|---|---|
| `place(block)` | `ts:fb` | Looks at the middle of the block's top and uses the item | A `ts:fb` appears. Returns it |
| `board(base)` | | Right-clicks the base. Without `base`, the nearest | The bot is on that base. Returns it |
| `getOff()` | | Sends `get_off` | The bot has no vehicle |
| `useTicket(mob)` | `ts:fb_ticket` | Right-clicks the mob | The mob's vehicle has changed |
| `shrink(base)` | `ts:fb_shrink_ray` | Looks at the base's middle and attacks it | The base is gone |

**BOT-6.** `board` returns at once if the bot is on that base. Before the click it puts away a ticket in the bot's hand and stops sneaking, because both make the click do something else.

**BOT-7.** What needs the bot to be on a base fails at once if it isn't.

## Each tick on a base

**BOT-8.** On boarding, the pilot takes over the base's position and yaw, without motion, and the server's `turnSpeed` from the synced config `ts_floatingbase-synced.toml` (3 if it isn't there).

**BOT-9.** In each tick on a base (`context.onVehicleTick`):

- **A driver** moves the base with the pilot, by the input of the running flight or none. It then sends the packet `vehicle_move` with the position, yaw, pitch 0 and whether it's on the ground. It sends this also when nothing moves.
- **Another passenger** takes the base's position and yaw from the server.

**BOT-10.** Then the bot's position is set to its seat, with no velocity and not on the ground. The seat is the bot's place among the players on board, counted from 0. Seats are (forward, up, side) from the middle of the base's bottom, turned with the base:

| Seat | Forward | Up | Side |
|---|---|---|---|
| 0 | 1.25 | 2.2 | 0 |
| 1 | 0 | 2.2 | −1 |
| 2 | 0 | 2.2 | 1 |
| 3 | −1.5 | 2.2 | −1 |
| 4 | −1.5 | 2.2 | 1 |

With a = −yaw − 90°, the offset is x = forward · cos a + side · sin a and z = side · cos a − forward · sin a.

**BOT-11.** When the server sends `vehicle_move`, it has refused a movement. The pilot then goes on from the position and yaw in it, without motion.

## Movement

This repeats `updateMotion`, `drive` and `move` of `FbEntity` on the driver's client. Distances are in blocks and angles in degrees, for one tick.

**BOT-12.** The input has three values: `forward` (−1 to 1), `turn` (how far to turn) and `rise` (how far to rise). Without electricity, `forward` and `turn` count as 0, and `rise` can only be upwards in water and only downwards elsewhere.

**BOT-13.** The speed factor is ½ in lava, ⅔ in water, and 1 elsewhere. The base is in a fluid if its hitbox, made 0.001 smaller on each side, overlaps a block of it. Waterlogged blocks count as water.

**BOT-14.** Each tick, in this order:

1. The motion and the turning of the last tick are multiplied by 0.05. If the base is on the ground, the upward motion is then lowered by 0.2.
2. Turning changes towards `turn`, by at most `turnSpeed` · factor, and is added to the yaw.
3. `forward` · 0.98 · factor is added to the motion in the direction of the new yaw: −sin(yaw) in x, cos(yaw) in z.
4. Upward motion changes towards `rise`, by at most 1. This change is multiplied by the factor, and divided by 25 while the base is afloat.
5. The base moves as far as blocks allow (BOT-15).

It's afloat if there's water at its position, and neither water nor a block with a collision shape 1.5 above it.

**BOT-15.** Collisions are checked for up and down first, then for the longer and then the shorter of the other two directions, each from where the one before ended. Where a direction is stopped short, its motion becomes 0. Going down and being stopped means on the ground; being stopped sideways means blocked. Blocks in parts of the world that aren't loaded count as full blocks.

**BOT-16.** The base has landed if it's on the ground, in water or in lava.

**BOT-17.** The landing speed is 1. It's 0.15 if a block would stop the base within the next 1.5 blocks down, or if there's water or lava under its middle within that distance, checked every 0.25.

## Flying

**BOT-18.** Each of these sets the input tick by tick until it's done:

| Function | Input | Done when |
|---|---|---|
| `flyTo({ x, y, z }, { cruise, reach })` | BOT-19 | BOT-19 |
| `turnTo({ x, z })` | `turn`: the angle to the target | That's less than 0.1 |
| `land()` | `rise`: the negative landing speed | The base has landed |

**BOT-19.** `flyTo` works in two parts. `reach` is 0.5 if left out, and `cruise` 4 above the higher of the base and the target.

- **While the target is further than `reach` away, seen from above:** `turn` is the angle to the target. `rise` is what's missing to `cruise`, and never downwards. `forward` is the distance, at most 1, but only when less than 0.5 is missing to `cruise` and the angle is less than 2; otherwise 0. If the base was blocked in the last tick, `cruise` becomes 2 above its position. So it climbs over what's in the way.
- **After that:** `rise` is the difference in height. It's done when that's less than 0.1, or when the base is on the ground above the target.

**BOT-20.** Only a driver can fly. Starting one of these functions ends the one that's running. `stop()` does only that. The ended one fails with "Stopped".

**BOT-21.** A flight fails when it isn't done and:

- the electricity is 0;
- the bot gets off, or leaves the server;
- for more than 100 ticks, the base has been less than 1 block and 1 degree from where it was.

## Rockets

**BOT-22.** `fireAt(position)` needs `ts:fb_sight`. A driver first turns the base to the target with `turnTo`, so it needs electricity.

**BOT-23.** A seat faces the base's yaw, plus 90° for a positive side and minus 90° for a negative one. If the target is more than 105° from that, `fireAt` fails.

**BOT-24.** It looks at the target, waits 2 ticks and sends `fire_rocket`. **Why wait:** the server fires along the last look it got.

**BOT-25.** It has worked when a `ts:fb_rocket` appears, and returns it.

## Panel

**BOT-26.** `openPanel()` sends `open_panel` and returns the panel once the window `ts_floatingbase:panel` is open and both its data values have arrived: 0 is the chest shown, 1 the fuel count. It fails after 60 ticks.

**BOT-27.** The panel has these members:

| Member | Does |
|---|---|
| `select(chest)` | Shows `fuel`, `rocket`, `misc`, or the bot's own chest 1 to 9 |
| `items()` | The items in the chest shown |
| `fuelCount` | The fuel in the fuel chest, whichever chest is shown |
| `deposit(name, count)`, `withdraw(name, count)` | Moves items between the chest shown and the bot's inventory |
| `close()` | Closes the panel |

**BOT-28.** The chests' numbers are 0 for `fuel`, 1 for `rocket`, 2 for `misc`, and 3 to 11 for the bot's own 1 to 9. `select` sends the number as a menu button click (the packet `enchant_item`). It waits until data value 0 has that number, at most 60 ticks. By then the slots are right too, because the server sends them first. If the chest is shown already, it does nothing.

**BOT-29.** Slots 0 to 53 are the chest, and 54 to 89 the bot's inventory.

**BOT-30.** `deposit` fails for items the chest doesn't take: `fuel` takes only `ts:fb_fuel`, and `rocket` only `ts:fb_rocket`. For `misc`, the server refuses the items in [PNL-18](06-panel.md#chests).

## Example script

**BOT-31.** `examples/commands.ts` lets the bot's owner (`owner` in its entry in the configuration) command it in chat: `!board`, `!fly <x> <y> <z>`, `!land`, `!stop` and `!off`. The bot answers "Done: " and the command when it's done, or with the error. It ignores everyone else.

## Kept in step with the mod

| What | Class | File in `bot` |
|---|---|---|
| Items, entities, messages, component, menu | `FbItems`, `FbEntities`, `FbEntity`, `FbRocketEntity`, `FbNetwork`, `FbDataComponents`, `FbMenus` | `plugin.json` |
| Seats, 105° view limit | `FbEntity` | `actions.ts` |
| Movement rules | `FbEntity` | `pilot.ts` |
| Chest numbers, the items each chest takes, data values | `FbPanelMenu` | `panel.ts` |
| Turning speed | `FbConfig` | `actions.ts`; the default is in `pilot.ts` |

## Tests

| Test | Checks |
|---|---|
| **BT-1** | `check-plugin` of mc-ts-bot passes |
| **BT-2** | A bot places a base, can't fly without electricity, and fuels it. It can't fire without rockets, and moves rockets into and out of the rocket chest, and one into the misc chest. It flies over a wall to a target, stops a flight, hits a block with a rocket, lands and gets off. The server has the base within 1 block of the target |
| **BT-3** | Getting off in the air fails. So does shrinking a base with a mob on board, with the mod's message |
| **BT-4** | The item of a shrunk base has the stored base |
| **BT-5** | A base with two bots lands on water. The passenger moves with it, can't turn it, and becomes the driver when the first gets off |
| **BT-6** | A bot without this plugin is refused, and the error names the three channels |

No test covers letting a mob off with a ticket, aiming from a window seat, lava, or the example script.
