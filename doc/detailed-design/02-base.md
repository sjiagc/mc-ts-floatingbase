# 2. The base

Previous: [Code structure](01-structure.md) · [Contents](design.md) · Next: [Passengers](03-passengers.md)

The base is [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java), a direct subclass of vanilla's `Entity`.

## State

| Field | Where it lives | Purpose |
|---|---|---|
| `DATA_ELECTRICITY` | Synced, saved | Electricity ([VEH-14](../spec/03-base.md#electricity)) |
| `fuelInventory`, `rocketInventory`, `miscInventory` | Server, saved | The three chests |
| `fuelWarning` | Server | Low-fuel messages |
| `lastRocketFired` | Server | Cooldown, in game time |
| `lastChargedPosition`, `lastChargedYRot` | Server | Where electricity was last charged |
| `rising`, `sinking` | Driver's client | Set by the keys |
| `autoLanding`, `heldForward`, `heldTurn` and related flags | Driver's client | Auto-landing |
| `deltaRotation` | The side in charge | Turning speed |
| `lastWindowFacing` | Client | Turning the view with the window |

## Tick

`tick` runs on every side. What it does depends on who is in charge of moving the base.

```mermaid
flowchart TD
    A[super.tick] --> B{isLocalInstanceAuthoritative?}
    B -- yes --> C[updateMotion: momentum and drift]
    C --> D{client?}
    D -- yes --> E[drive: the driver's input]
    D -- no --> F[move]
    E --> F
    B -- no --> G[stand still; interpolation moves it]
    F --> H{server?}
    G --> H
    H -- yes --> I[updateElectricity]
    I --> J[chargeElectricityForMovement]
    J --> K[fuelWarning.tick]
    K --> L[regular checks]
    L --> M[applyEffectsFromBlocks and push neighbours]
    H -- no --> M
```

The regular checks ([VEH-23](../spec/03-base.md#regular-checks)) use `tickCount`, with the intervals `CHASER_CHECK_INTERVAL`, `MOB_FIT_CHECK_INTERVAL` and `NIGHT_VISION_REFRESH_INTERVAL`.

## Movement

- **Who is in charge:** vanilla decides from `getControllingPassenger`, which returns the first passenger if it's a player ([PAS-4](../spec/04-passengers.md#seats)). With a driver, `isLocalInstanceAuthoritative` is true on that player's client, and vanilla sends its positions to the server ([VEH-6](../spec/03-base.md#movement)).
- **`updateMotion`** applies `MOMENTUM` and the drift ([VEH-7](../spec/03-base.md#movement), [VEH-8](../spec/03-base.md#movement)).
- **`drive`** reads the driver's `zza` and `xxa` and the rise and sink flags, updates auto-landing, applies the rule for an empty battery, then `speedMultiplier` ([VEH-9](../spec/03-base.md#movement) to [VEH-11](../spec/03-base.md#movement)). The sign of `xxa` is turned round: positive is left, but yaw grows to the right.
- **`isAboveWater`** is the test for floating at the surface ([VEH-12](../spec/03-base.md#movement)). It is also part of the rule for getting off.
- **Smoothing:** `createInterpolationHandler` returns a `LinearInterpolationHandler` ([VEH-13](../spec/03-base.md#movement)).
- **`isFlyingVehicle`** returns true so that the server doesn't kick the driver.

## Electricity

- **Charging:** `chargeElectricityForMovement` compares the position with the one at the last charge ([VEH-15](../spec/03-base.md#electricity)). It measures the result of the movement, not the input, because the server never sees a driver's input for the base.
- **Teleports:** `teleportSetPosition` and `teleportTo` both set `lastChargedPosition` to null, so the next tick only records the new position ([VEH-16](../spec/03-base.md#electricity)). A change of dimension makes a new entity, which starts with null too.
- **Burning:** `updateElectricity` asks `FbFuelInventory.deductFuel`, which returns how many items it could *not* take ([VEH-18](../spec/03-base.md#electricity)). If any were burned, it tells `fuelWarning`.

## Fuel warnings

[FbFuelWarning](../../src/main/java/ts/mc/fb/entity/FbFuelWarning.java) is one object per base, called from three places:

| Call | From |
|---|---|
| `onPlayerBoarded` | `addPassenger` |
| `onFuelBurned` | `updateElectricity` |
| `tick` | `tick`, after charging, so that it sees this tick's cost |

`tick` compares the driver, the red condition and the electricity with those of the previous tick to find the events in [VEH-20](../spec/03-base.md#fuel-warnings). It needs no hook for a driver leaving.

- `boarding` maps each player who has just boarded to the time their delay ends. A passenger who becomes the driver within that delay waits for the rest of it.
- `warnDriverAt` is the time of the driver's pending warning, or −1. While it's pending, repeats are held back.
- `warnIfLow` sends the message and sets `lastWarnedAt`, whatever the trigger was, so a repeat always comes a full interval after the last warning.

## Damage and shrinking

`hurtServer` refuses everything that `canBeShrunkBy` doesn't allow, then anything while `isVehicle` is true ([ITM-6](../spec/02-items.md#shrinking-a-base), [ITM-7](../spec/02-items.md#shrinking-a-base)). `dropAsItem` stores the contents and drops the item.

`ignoreExplosion` keeps blasts from pushing or damaging the base ([VEH-3](../spec/03-base.md#shape)). `isPushable` is false, while `canBeCollidedWith` is true, which makes it solid.

## Saving

`addAdditionalSaveData` and `readAdditionalSaveData` handle the three keys in [VEH-24](../spec/03-base.md#saving). `saveContents` and `loadContents` reuse exactly these methods to write the item's `STORED_BASE` component and read it back, so a new saved value is carried by the item without extra code ([VEH-25](../spec/03-base.md#saving), [VEH-26](../spec/03-base.md#saving)).

[FbItem](../../src/main/java/ts/mc/fb/item/FbItem.java) places a base from an item, along the lines of vanilla's `BoatItem`. Its tooltip reads the raw tag instead of making a base, so it depends on the key names and on vanilla's container format.
