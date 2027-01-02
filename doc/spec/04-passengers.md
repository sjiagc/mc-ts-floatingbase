# 4. Passengers

Previous: [The base](03-base.md) · [Contents](spec.md) · Next: [Rockets](05-rockets.md)

## Seats

**PAS-1.** A base has 5 player seats on the upper deck and 4 mob places on the lower deck. The settings `maxPlayerPassengers` and `maxOtherPassengers` can lower these numbers. The two kinds don't take each other's seats.

**PAS-2.** A passenger's seat is its position among passengers of its own kind, in boarding order. When someone leaves, those after them move up.

**PAS-3.** Passengers' feet are at these offsets, whatever their size:

| Seat | Forward | Up | Side | Faces |
|---|---|---|---|---|
| Player 1 (driver) | 1.25 | 2.2 | 0 | Forwards |
| Player 2 | 0 | 2.2 | −1 | Left window |
| Player 3 | 0 | 2.2 | 1 | Right window |
| Player 4 | −1.5 | 2.2 | −1 | Left window |
| Player 5 | −1.5 | 2.2 | 1 | Right window |
| Mob 1 | 1 | 0.5625 | −0.875 | Forwards |
| Mob 2 | 1 | 0.5625 | 0.875 | Forwards |
| Mob 3 | −1 | 0.5625 | −0.875 | Backwards |
| Mob 4 | −1 | 0.5625 | 0.875 | Backwards |

Vanilla subtracts a passenger's own attachment point, so add it back. These offsets match the seats and carpets in the [model](09-art.md#the-base-model). Window seats are a whole block to the side to leave room for sitting players' legs.

**PAS-4.** The driver is the first passenger on the base, if that's a player. If a mob boarded first, the base has no driver, even with players on board.

**PAS-5.** Mobs' head and body are turned to face the way their place faces, every tick.

**PAS-6.** A player's body faces the way their seat faces. Their view is their own, but limited to 105° either side of that.

**PAS-7.** The driver's view turns along with the base.

**PAS-8.** In a window seat, the view turns to the window once on sitting down, then along with the window when the base turns or the player moves to another window seat. Only that player's own client does this. It must compare with the last direction the window faced, not react to boarding. **Why:** the client removes and re-adds every passenger whenever anyone gets on or off.

## Which mobs can ride

**PAS-9.** These can't ride: anything that isn't a living entity, players (in mob places), water animals, mobs in the tag `c:bosses`, and mobs in the tag `minecraft:cannot_be_pushed_onto_boats` (such as the Creaking). **Why:** bosses are out because the Ender Dragon's hitbox is made of parts that don't scale.

**PAS-10.** A mob can board a base now if its kind can ride, it isn't riding anything, nothing is riding it, and a mob place is free. Mobs board only with an FB Ticket ([ITM-10](02-items.md#fb-ticket)).

**PAS-11.** Nobody can mount a mob that is on a base. **Why:** the rider would stick up through the upper deck.

## Shrinking big mobs

**PAS-12.** A mob on board is scaled down, never up, until it is at most 1.9 blocks tall **and** 1.1 blocks wide. Camels (including camel husks) and sniffers get 0.9 wide instead. **Why:** a hitbox doesn't show how far a mob's head reaches; at these widths long mobs keep their heads inside the walls.

**PAS-13.** The factor is worked out from the hitbox the mob has when standing, without the base's own scaling. It is applied when the mob boards and checked again every 20 ticks, since a baby can grow up on board. Differences below 0.001 are ignored.

**PAS-14.** The scaling is a modifier, `ts_floatingbase:fit_in_base`, on vanilla's `scale` attribute: amount = factor − 1, operation "add multiplied total". It must not be saved. Vanilla then changes the model and the hitbox and tells the clients.

**PAS-15.** The modifier is removed when the mob leaves the base for any reason, before a place to put it is chosen, so that there's room for its full size. After loading a world, passengers board again and are shrunk again.

Examples: a horse (1.4 wide) becomes 1.1 wide; a zombie (1.95 tall) becomes 1.9 tall; a pig keeps its size.

## Safety

These apply to every passenger, player or mob, unless stated otherwise.

**PAS-16.** All damage is cancelled, except damage in the tag `minecraft:bypasses_invulnerability` (the void and `/kill`).

**PAS-17.** Flames are put out every tick. While the base touches water, air is refilled every tick. Passengers aren't thrown off under water.

**PAS-18.** Mobs don't see passengers: their visibility to mobs is 0, and a mob can't choose one as its target. Every 10 ticks, any mob within 48 blocks of the base's hitbox that is targeting one of its passengers loses that target, and a neutral mob also stops being angry.

**PAS-19.** Players on board get Night Vision:

- It is given on boarding and renewed every 200 ticks, lasting 600 ticks. **Why:** vanilla makes it flicker in its last 200 ticks, so each renewal needs a margin.
- It is marked ambient and shows neither particles nor an icon.
- It is not given to a player whose own Night Vision isn't ambient and has more than 600 ticks left, because that would hide the potion's icon.
- On leaving, it is removed if it is ambient and has 600 ticks or fewer left. A potion's effect stays.

**PAS-20.** Under water, players on board see clearly ([CLI-19](07-client.md#hud-and-fog)).

**PAS-24.** Passengers can't get harmful effects (vanilla's category `HARMFUL`), whatever they come from: a Warden's Darkness, an Elder Guardian's Mining Fatigue, potions, food or `/effect`. Other effects work as usual. Effects a passenger had before boarding stay and run out normally.

## Getting off

**PAS-21.** Players get off with Sneak, but only where it is safe:

- the base is **not** touching lava, **and**
- there is **no** water 1.5 blocks above its bottom, **and**
- it rests on something, **or** floats at the surface ([VEH-12](03-base.md#movement)).

"Rests on something" means it is on the ground, or would collide if it were 0.05 lower. **Why:** a freshly placed base isn't marked as on the ground until it moves.

**PAS-22.** The server enforces this: it cancels a sneaking player's dismount where it isn't safe. All other reasons to leave always work: the base being removed, or the player dying, teleporting or leaving the game. [Chapter 7](07-client.md#sneak) describes how the client uses Sneak.

## Where passengers are put

**PAS-23.** Someone getting off is put just outside the hitbox: (base width + passenger width) ÷ 2 + 0.05 from the middle. Try these in turn and take the first that works:

1. **A safe floor.** Look at the height of the base's bottom, then one block lower, then each block up to the base's top. At each height, try the directions in vanilla's order for the passenger's facing: right, left, the corners, behind, ahead. Vanilla's safe-dismount search decides what a safe floor is, which excludes lava and fire. The passenger must fit there in one of its poses.
2. **Water beside the base,** in the same directions, at the height of the base's bottom.
3. **On top of the base,** if the passenger fits.
4. **Where the passenger already is.**
