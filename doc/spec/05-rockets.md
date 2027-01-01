# 5. Rockets

Previous: [Passengers](04-passengers.md) · [Contents](spec.md) · Next: [Panel and storage](06-panel.md)

## Firing

**RKT-1.** Any player on a base with an FB Sight in the main hand can fire, not only the driver. The client sends `fire_rocket` for each Ctrl + left click ([CLI-1](07-client.md#keys)), and the server decides.

**RKT-2.** The server makes these checks in order and stops at the first that fails. Only the last three show a message. A refused shot costs nothing and doesn't start the cooldown.

| | Check | Message |
|---|---|---|
| 1 | The player is on a base with an FB Sight in the main hand | None |
| 2 | At least 10 ticks since this base's last rocket, whoever fired it | None |
| 3 | The rocket chest holds an FB Rocket | `fire_rocket.no_rocket` |
| 4 | The base has at least 20 electricity | `fire_rocket.no_power`, with 20 and the electricity left |
| 5 | No block is too close on the side aimed at (RKT-3) | `fire_rocket.too_close`, with the distance and the clearance |

The distance in the last message has one decimal and is rounded down, so it never shows the clearance itself. The cooldown isn't saved, and the first shot must never be blocked by it.

**RKT-3. Clearance.** The side aimed at is the axis direction (up, down, north, south, east or west) closest to the shooter's view: the one of x, y and z with the largest absolute value, with its sign. On that side, no block may be closer to the base's hitbox than the setting `rocketClearance` ([CFG-2](08-settings-and-texts.md#settings)), 8 blocks by default, measured along the axis. At 0 there is no such check. **Why:** 8 is twice the explosion's radius; it protects the surroundings of the base.

**RKT-4.** Only blocks straight ahead of that side of the hitbox count, in an area as wide and high as the side, with a tolerance of 0.001 for rounding. Only blocks with a collision shape count, so water, lava and plants don't. Blocks on the other sides never count, nor do blocks inside the hitbox that don't stick out on this side.

**RKT-5.** So a base on the ground can fire level or upwards, but not when the view is mostly downwards. The rocket always leaves through the mouth (RKT-7), so when a passenger aims to the side or backwards, a wall close in front of the bus isn't checked and can be hit. This is accepted.

**RKT-6.** A shot takes one FB Rocket from the first slot that has one and 20 electricity, however many are on board. That is about one second of driving at full speed with one passenger.

**RKT-7.** The rocket's centre starts in the middle of the cat's grin, at offset (2.375, 1.11875, 0). It leaves straight ahead, level, at launch speed. Its firing line starts at the shooter's eyes and follows their view at that moment.

**RKT-8.** It launches with vanilla's firework launch sound, category players, volume 3.0, pitch 0.8. Its owner is the shooter, so kills count as theirs.

## Flight

**RKT-9.** The rocket is a projectile without gravity or drag, in water too. Its constants are:

| | Per tick | Per second |
|---|---|---|
| Launch speed | 0.45 blocks | 9 blocks |
| Top speed | 4.5 blocks | 90 blocks |
| Acceleration | 0.405 blocks per tick | From launch to top speed in half a second |
| Turning | 9° | 180° |

**RKT-10.** After each tick's move, it sets the movement for the next tick:

1. **Turning:** while its speed along the firing direction is below launch speed (with a tolerance of 0.0001), it turns 9° the shortest way towards the firing direction, at launch speed. If the target is exactly backwards, it turns sideways, around the vertical axis.
2. **Joining the line:** once it points in the firing direction, it accelerates along it to top speed. At the same time it moves at a right angle towards the firing line, by the distance left but at most 0.45 a tick.
3. **On the line:** it flies on at top speed.

It always points along the direction in step 1 or the firing direction, not along its sideways movement. There's no saved step: the speed along the firing direction tells the steps apart.

**RKT-11.** The firing line (a point, and a direction of length 1) is synced to clients, which steer the rocket themselves with the same rules. Synced values are floats, which are coarse far from the world's origin, so the server steers by its own exact point.

**RKT-12.** The rocket's position is its **centre**, unlike other entities', and its hitbox is centred on it. **Why:** vanilla looks for hits along the path of the position, so the rocket hits exactly what was under the crosshair.

**RKT-13.** It never hits the base it was fired from, or anyone on that base, at any time. It isn't stopped by blocks other than through this hit check, so it can start inside the cat's face. **Why:** the rocket can curve back past its base, and a base at full speed overtakes a rocket that is still turning.

**RKT-14.** If something deflects it, its firing line becomes its new path.

**RKT-15.** A target nearer than the point where the rocket joins the line is hit off-centre. This is accepted.

## Ending

**RKT-16.** The rocket explodes on the first block or entity it hits, or in mid-air after 60 ticks.

**RKT-17.** If its next position is outside the area where the server ticks entities, it disappears without exploding. **Why:** it would otherwise hang there, be saved, and fly on when a player came near.

**RKT-18.** The explosion has power 4, like TNT, breaks blocks the way TNT does, starts no fires, and uses vanilla's explosion sound. On a hit, its centre is 0.1 blocks back along the path, so that it isn't inside the block. With the game rule `tnt_explodes` off, the rocket disappears without exploding.

**RKT-19.** Passengers are safe from it ([PAS-16](04-passengers.md#safety)), and so are bases ([VEH-3](03-base.md#shape)).

**RKT-20.** The rocket saves `life` (ticks flown), `firingDirection` and `firingPoint`, besides what every projectile saves.

## Looks

**RKT-21.** The [model](09-art.md#the-rocket-model) is drawn exactly 1 block long (scaled by 16/21), toes first along its heading. It is drawn up to 160 blocks away; vanilla's rule would stop at about 29.

**RKT-22. Trail.** Each tick the client puts particles without any motion along the path the **nozzle** covered in the **previous** tick. The nozzle is 11/21 block behind the centre.

- There are 2 particles per block, rounded up, and at least 1.
- They alternate between vanilla's copper fire flame, first, and smoke.
- In the first tick there's no earlier position, so there's just one, at the nozzle.

**Why:** the rocket is drawn moving along this tick's path during the tick, so particles on that path would appear in front of it.

**RKT-23.** When a client sees the rocket hit something, it holds it at that point until the server's explosion arrives.

**RKT-24. Green explosion.** The explosion uses the mod's own particles, for both its small and its large effect:

- **Puff** (`fb_rocket_explosion`): vanilla's huge explosion particle with vanilla's textures, tinted a random mix between (0.27, 0.51, 0.30) and (0.60, 0.92, 0.60).
- **Emitter** (`fb_rocket_explosion_emitter`): invisible, lasts 8 ticks, and makes 6 puffs a tick. Each is offset on every axis by the difference of two random numbers from 0 to 1, times 4. A puff's size parameter is the emitter's age ÷ 8.
- **Broken blocks** throw out copper fire flame (scaling 0.5, speed 1) and smoke (scaling 1, speed 1), equally often.

Other explosions in the game look as usual.
