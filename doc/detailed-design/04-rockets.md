# 4. Rockets

Previous: [Passengers](03-passengers.md) · [Contents](design.md) · Next: [Panel and storage](05-panel-and-storage.md)

Firing is in [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java), flight in [FbRocketEntity](../../src/main/java/ts/mc/fb/entity/FbRocketEntity.java).

## From click to explosion

```mermaid
sequenceDiagram
    participant P as Player's client
    participant S as Server: FbEntity
    participant R as Server: FbRocketEntity
    participant C as All clients
    P->>S: fire_rocket
    S->>S: fireRocket: checks, take rocket and electricity
    S->>R: launch with mouth, direction and firing line
    R->>C: spawn, synced firing line
    loop each tick, both sides
        R->>R: trace path, move, steer
        C->>C: trail, trace path, move, steer
    end
    R->>R: onHit or LIFETIME: explode
    R->>C: explosion with green particles
```

## Firing

- **`canFireRockets`** is the single test for "on a base with an FB Sight". The server uses it before firing, and the client for aiming and the key context ([RKT-1](../spec/05-rockets.md#firing)).
- **`fireRocket`** makes the checks in the order of [RKT-2](../spec/05-rockets.md#firing). Clearance comes last because it looks at thousands of blocks. That is also why the setting stops at 16.
- **Cooldown:** `lastRocketFired` starts at −`ROCKET_COOLDOWN`. `Long.MIN_VALUE` would overflow in the subtraction and block every shot.
- **Clearance:** the distance is `FbConfig.ROCKET_CLEARANCE`, and 0 always passes, because no distance is below it. `distanceToNearestBlock` goes through `getBlockCollisions`, so what counts is what a rocket can hit ([RKT-3](../spec/05-rockets.md#firing)). `isBehind` works in the base's own directions, along and across, and adds how far the block reaches in each ([RKT-4](../spec/05-rockets.md#firing)).
- **Launch point:** `MOUTH_OFFSET` is written with the model coordinates it comes from ([RKT-7](../spec/05-rockets.md#firing)).

## Flight

`tick` does the same on both sides, except where noted:

1. Trace this tick's path with `ProjectileUtil.getHitResultOnMoveVector`.
2. **Server:** handle a hit; stop if `LIFETIME` is over; disappear if the next position isn't entity-ticking ([RKT-17](../spec/05-rockets.md#ending)).
3. **Client:** add the trail; on a hit, wait at that point ([RKT-23](../spec/05-rockets.md#looks)).
4. Move with `setPos`, then call `steer` for the next tick's movement.

**`steer`** implements the three steps of [RKT-10](../spec/05-rockets.md#flight) without remembering which one it is in. While the rocket is turning, its speed along the firing direction is below `LAUNCH_SPEED`; afterwards it never is. So there is nothing to save or sync, and a client that starts seeing the rocket halfway steers correctly. `SPEED_TOLERANCE` absorbs the rounding of movement sent to clients.

**The firing line** is synced as `DATA_FIRING_DIRECTION` and `DATA_FIRING_POINT`. The server keeps its own exact `firingPoint` ([RKT-11](../spec/05-rockets.md#flight)).

**Rotation** is set from the heading at the end of `steer`. Vanilla's `updateRotation` follows the movement and lags behind in a turn this tight.

**Position as centre:** `makeBoundingBox` moves the hitbox down by half its height ([RKT-12](../spec/05-rockets.md#flight)).

## Hits

- **`canHitEntity`** leaves out the owner's vehicle and everyone on it for the whole flight ([RKT-13](../spec/05-rockets.md#flight)). Vanilla does this only until a projectile has cleared its owner.
- **Deflection:** `onDeflection` sets a new firing line. `tick` notices that the movement changed and carries on from the next tick ([RKT-14](../spec/05-rockets.md#flight)).

## Explosion

`explode` removes the rocket first, then checks the game rule `TNT_EXPLODES` ([RKT-18](../spec/05-rockets.md#ending)). It calls the variant of `level.explode` that takes particles and a sound, passing the mod's two particle types and `EXPLOSION_BLOCK_PARTICLES`. Other explosions are therefore untouched ([RKT-24](../spec/05-rockets.md#looks)).

[FbRocketExplosionParticles](../../src/main/java/ts/mc/fb/client/render/FbRocketExplosionParticles.java) supplies both particles. The puff is vanilla's `HugeExplosionParticle` with a colour set. The emitter is written anew, because vanilla's always makes vanilla's puffs.

## Trail

`addTrail` works out the nozzle's position from the current rotation and fills the path since the last tick, kept in `lastNozzle` ([RKT-22](../spec/05-rockets.md#looks)).

## Drawing

[FbRocketRenderer](../../src/main/java/ts/mc/fb/client/render/FbRocketRenderer.java) scales and turns [FbRocketModel](../../src/main/java/ts/mc/fb/client/render/FbRocketModel.java) ([CLI-21](../spec/07-client.md#drawing-the-base)). `shouldRenderAtSqrDistance` raises the distance at which it's drawn ([RKT-21](../spec/05-rockets.md#looks)).
