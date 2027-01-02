# 3. The base

Previous: [Items and progression](02-items.md) · [Contents](spec.md) · Next: [Passengers](04-passengers.md)

## Shape

**VEH-1.** The hitbox is 5 × 5 blocks from above and 4.625 tall. Like every Minecraft hitbox, it doesn't rotate. The model is 4.375 tall and 5 wide across its paws and ears; the tail and the last pair of paws stick out 1/8 block behind the hitbox. The [dimension drawing](images/fb-dimensions.svg) shows both decks.

**VEH-2.** The base is a plain entity, not one of vanilla's vehicle types, because its movement and seats don't fit them.

**VEH-3.** Its physical behaviour:

- Other entities can't push it, and they collide with it as with a solid block.
- It can be targeted, for boarding and hitting.
- It steps up ledges of up to 0.9999 blocks.
- It takes no fall damage, is immune to fire, and explosions neither push nor damage it.
- Its pitch is always 0.
- Picking it with the middle mouse button gives a new, empty Floating Base item.
- It counts as a flying vehicle, so the server doesn't kick its driver for floating.

**VEH-4.** Every tick it pushes the pushable entities touching it (its hitbox grown by 0.2 sideways and shrunk by 0.01 up and down), except its passengers. It pushes another base only if that base's bottom is below its own top, and any other entity only if that entity's bottom is at or below its own. Bumping into it never makes a mob board.

## Interaction

**VEH-5.** Right-clicking the base boards it, if there's a free seat. Sneaking and right-clicking opens its panel on the fuel chest instead.

## Movement

**VEH-6.** Movement works like vanilla's boats: the driver's client simulates it and the server accepts the positions. Without a driver the server simulates it. All other clients only follow.

**VEH-7.** Each tick, the side in charge does the following, in this order:

1. Multiply the motion and the turning speed by 0.05. Treat a motion component of 0.000001 or less as 0.
2. Add the drift from the table in VEH-8 to the vertical motion.
3. If there's a driver and this is their client, apply their input (VEH-9).
4. Move, colliding with blocks.

**Why:** the low factor makes the base stop almost at once when input stops.

**VEH-8.** The vertical drift is:

| Situation | Drift per tick |
|---|---|
| Driver, on the ground | −0.2 |
| Driver, elsewhere | 0 |
| No driver, floating at the surface | 0 |
| No driver, otherwise touching water | +0.2 |
| No driver, elsewhere | −0.2 |

So an empty base rises to the water's surface, settles on land, and sinks in lava.

**VEH-9.** The driver's input adds this each tick, times the speed factor in VEH-10:

- **Driving:** the player's forward input (about 1 for W, −1 for S) along the way the base faces.
- **Turning:** `turnSpeed` degrees (3 by default) for A or D, added to the turning speed, which is then added to the yaw.
- **Rising or sinking:** +1 for Rise, −1 for Sink, or the value auto-landing asks for ([CLI-9](07-client.md#auto-landing)). Rise wins over Sink. While the base floats at the surface, this is divided by 25.

With VEH-7 this gives a top speed of about 21 blocks a second, driving, rising or sinking alike.

**VEH-10.** The speed factor is 1/2 when touching lava, otherwise 1/1.5 when touching water (at the surface too), otherwise 1.

**VEH-11.** With no electricity, driving and turning do nothing. In water the base can still rise but not sink; elsewhere it can still sink but not rise.

**VEH-12.** "Floating at the surface" means: water at the base's position (waterlogged blocks count), and 1.5 blocks above it no water and no block with a collision shape.

**VEH-13.** Clients that aren't in charge smooth the base's movement linearly over 10 steps. **Why:** plain entities aren't smoothed at all, and the base visibly jumped.

## Electricity

**VEH-14.** Electricity is a decimal number that starts at 0, has no upper limit, and is synced to clients as entity data.

**VEH-15. Cost of moving.** Each tick the server compares the base's position and yaw with those of the previous tick and takes off:

> (blocks moved + degrees turned ÷ 5) × number of passengers ÷ speed factor

It never goes below 0. All passengers count, players and mobs. An empty base moves for free. The same distance costs 1.5 times as much in water and twice as much in lava.

**VEH-16.** Teleporting is free: it resets the point that the next tick is measured from.

**VEH-17.** Firing a rocket costs 20 ([RKT-6](05-rockets.md#firing)).

**VEH-18. Burning fuel.** Each server tick, before charging for movement, if electricity is below `rechargeBelow` (100), the base burns up to `fuelBurnBatch` (4) FB Fuel from the fuel chest, first slots first. Each gives `fuelElectricity` (500).

## Fuel warnings

**VEH-19.** A warning is an overlay message. It only shows while the fuel chest holds 10 FB Fuel or fewer:

- **Red,** `fuel.empty`, with the electricity left: the chest has no fuel **and** electricity is 500 or less.
- **Yellow,** `fuel.low`, with the fuel left: otherwise.

**VEH-20.** These events trigger a warning:

| Event | Who sees it |
|---|---|
| A player boards as the driver, 3 seconds after boarding | The driver |
| A passenger becomes the driver because the driver left | The new driver, at once, or 3 seconds after they boarded if that's later |
| The base burns fuel | All players on board |
| The condition for red becomes true | All players on board |
| Electricity went down this tick, and the last warning was 10 seconds ago or more | All players on board |

**Why:** vanilla shows its hint for getting off in the same place for the first 3 seconds. While the driver's own warning is waiting, the last event doesn't apply. A parked base uses no electricity, so its warning doesn't repeat.

**VEH-21.** The warning state is kept per base, on the server only, and isn't saved.

## Damage

**VEH-22.** Only an FB Shrink Ray breaks a base: see [ITM-6 to ITM-8](02-items.md#shrinking-a-base).

## Regular checks

**VEH-23.** On the server, the base does these checks at a fixed interval, counted from its own age:

| Every | Check |
|---|---|
| 10 ticks | Mobs chasing a passenger give up ([PAS-18](04-passengers.md#safety)) |
| 20 ticks | Mobs on board still fit ([PAS-13](04-passengers.md#shrinking-big-mobs)) |
| 200 ticks | Night Vision is renewed ([PAS-19](04-passengers.md#safety)) |

## Saving

**VEH-24.** The base saves these, besides what every entity saves:

| Key | Content |
|---|---|
| `electricity` | Float |
| `fuelInventory` | The fuel chest, in vanilla's container format (`Items`) |
| `rocketInventory` | The rocket chest, the same way |
| `miscInventory` | The misc chest, the same way |

Missing keys load as 0 or empty. Passengers are saved by vanilla.

**VEH-25.** The data component `ts_floatingbase:stored_base` on a Floating Base item holds the same four keys as a custom data tag. It is saved, and also sent to clients. **Why:** the tooltip needs it, and moving an item in a Creative inventory would otherwise erase it.

**VEH-26.** Shrinking a base writes this component, and placing the item reads it back. The players' own chests aren't part of it.
