# 3. Passengers

Previous: [The base](02-base.md) · [Contents](design.md) · Next: [Rockets](04-rockets.md)

Most of this is in [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java). Rules that hook into other entities' events are in [FbCommonEvents](../../src/main/java/ts/mc/fb/FbCommonEvents.java).

## Seats

Seats aren't stored anywhere. `seatIndex` counts the passengers of the same kind that come before this one, so seats follow from vanilla's passenger list, which is already saved and synced ([PAS-2](../spec/04-passengers.md#seats)).

| Method | Does |
|---|---|
| `canAddPassenger` | Checks the limit for the passenger's kind |
| `getPassengerAttachmentPoint` | Looks up the offset in `PASSENGER_PLAYER_OFFSETS` or `PASSENGER_OTHER_OFFSETS`, adds back the passenger's own attachment point, and turns it with the yaw ([PAS-3](../spec/04-passengers.md#seats)) |
| `seatFacing` | Gives the direction a seat faces |
| `positionRider` | Runs every tick: refills air, puts out fire, and sets where passengers face |
| `clampRotation` | Limits a player's view, like a boat does ([PAS-6](../spec/04-passengers.md#seats)) |

**The view in window seats:** each client decides where its own player looks, so `turnViewWithWindow` runs only for the local player ([PAS-8](../spec/04-passengers.md#seats)). It keeps the last direction in `lastWindowFacing`. `tick` clears that when the local player is no longer on board, and `positionRider` clears it when they are the driver.

## Shrinking mobs

```mermaid
sequenceDiagram
    participant V as Vanilla
    participant B as FbEntity
    participant M as Mob
    V->>B: addPassenger
    B->>M: fitMob: add scale modifier
    loop every MOB_FIT_CHECK_INTERVAL
        B->>M: fitMob: adjust if it grew
    end
    V->>B: removePassenger
    B->>M: restoreMobSize: remove modifier
    V->>B: getDismountLocationForPassenger
```

- **`fitMob`** works out the factor that would make the mob just fit ([PAS-12](../spec/04-passengers.md#shrinking-big-mobs)). The mob's current size already includes the current factor, so the new one is the current factor times what's still needed, and at most 1.
- **Standing size:** it uses `getDimensions(Pose.STANDING)`, because a sitting camel is lower.
- **Not saved:** the modifier is transient. Loading a base adds its passengers again, which calls `addPassenger` and so `fitMob` ([PAS-15](../spec/04-passengers.md#shrinking-big-mobs)).
- **Order:** vanilla removes the passenger before it asks for a place to put it, so restoring the size in `removePassenger` is early enough.

## Safety

| Requirement | Where |
|---|---|
| [PAS-16](../spec/04-passengers.md#safety) no damage | `onIncomingDamage` cancels `LivingIncomingDamageEvent` |
| [PAS-17](../spec/04-passengers.md#safety) fire and air | `positionRider`; `canBeRiddenUnderFluidType` keeps riders on under water |
| [PAS-18](../spec/04-passengers.md#safety) not seen | `onVisibility` and `onChangeTarget`; `makeChasersGiveUp` for mobs already chasing |
| [PAS-19](../spec/04-passengers.md#safety) Night Vision | `giveNightVision` from `addPassenger` and every `NIGHT_VISION_REFRESH_INTERVAL`; removed in `removePassenger` |
| [PAS-24](../spec/04-passengers.md#safety) no harmful effects | `onEffectApplicable` refuses them in `MobEffectEvent.Applicable`, on the server only |
| [PAS-11](../spec/04-passengers.md#which-mobs-can-ride) no riding of mobs | `onMount` cancels `EntityMountEvent` |

**Night Vision and potions:** the "ambient" mark tells the base's effect from a potion's, since potions never set it. Vanilla copies the display flags of a newer effect onto the existing one, which is why a longer potion isn't refreshed.

## Tickets

[FbTicketItem](../../src/main/java/ts/mc/fb/item/FbTicketItem.java) listens to `PlayerInteractEvent.EntityInteract`, which fires before the target's own interaction ([ITM-9](../spec/02-items.md#fb-ticket)). It cancels the event on both sides and does the work on the server only.

- **On a base,** `mobInSight` traces the view through the base's hitbox to its mobs ([ITM-11](../spec/02-items.md#fb-ticket)).
- **`useOn`** loads or unloads. It uses up the ticket only when the mob's vehicle has really changed.
- **Who may board** is decided by `FbEntity.isAllowedPassengerMob` (the kind of mob) and `FbEntity.canBoard` (this mob and this base, now). They are separate so that the player gets the right message ([ITM-10](../spec/02-items.md#fb-ticket)).

## Getting off

The rule in [PAS-21](../spec/04-passengers.md#getting-off) is `isSafeToDismount`. It is used in three places, so that the client never predicts something the server refuses:

| Where | What for |
|---|---|
| `FbClientEvents.onMovementInputUpdate` | Holds Sneak back where getting off isn't safe |
| `FbCommonEvents.onMount` | The server's own check for a sneaking player ([PAS-22](../spec/04-passengers.md#getting-off)) |
| `FbNetwork.handleGetOff` | The driver's tap at the surface |

`isResting` also looks for a collision just below the base, because `onGround` isn't updated until the base moves.

`onMount` refuses only a living player who is sneaking, while the base still exists. That leaves every other reason to dismount alone.

`getDismountLocationForPassenger` tries the places in [PAS-23](../spec/04-passengers.md#where-passengers-are-put). `findDismountSpot` uses vanilla's `DismountHelper`, and `fitsAt` tries the passenger's poses and sets the one that fits.
