# 10. Rebuild plan and acceptance tests

Previous: [Art](09-art.md) · [Contents](spec.md)

## Build order

After each step the mod builds and starts, so problems show up early.

| Step | Build | Chapters | Then |
|---|---|---|---|
| 1 | The project, metadata, and ts-common as a dependency | [1](01-platform.md) | The game starts with the mod listed |
| 2 | Items, creative tab, icons, item models, translations | [2](02-items.md), [8](08-settings-and-texts.md), [9](09-art.md) | The six items show with their icons |
| 3 | Recipes and advancements | [2](02-items.md) | AT-1, AT-2 |
| 4 | The base entity with its model; placing and shrinking | [2](02-items.md), [3](03-base.md), [9](09-art.md) | AT-3, AT-36 |
| 5 | Settings, seats, driving, Rise and Sneak | [3](03-base.md), [4](04-passengers.md), [7](07-client.md), [8](08-settings-and-texts.md) | AT-5 to AT-8, AT-37 |
| 6 | Chests, panel, hoppers | [6](06-panel.md) | AT-4, AT-15 to AT-17, AT-34 |
| 7 | Electricity, fuel, fuel warnings | [3](03-base.md) | AT-9, AT-10, AT-32, AT-33 |
| 8 | Tickets, mob places, shrinking mobs, safety | [2](02-items.md), [4](04-passengers.md) | AT-11 to AT-14, AT-29 to AT-31 |
| 9 | Rocket entity, model, trail, explosion, firing | [5](05-rockets.md), [9](09-art.md) | AT-18 to AT-22, AT-35 |
| 10 | Aiming, auto-landing, immersive view, HUD and fog | [7](07-client.md) | AT-23 to AT-26 |
| 11 | A dedicated server with two clients | All | AT-27, AT-28 |

If the old project is still available, copy `tools/catbus` and the PNG files instead of redoing the art. Otherwise build it from [chapter 9](09-art.md).

## Acceptance tests

Unless a test says otherwise, use Survival mode, default settings and the default keys.

| Test | Do this | Expect | Checks |
|---|---|---|---|
| AT-1 | Craft all six items | Each recipe makes one item and shows in the recipe book's TS tab | ITM-14, ITM-15 |
| AT-2 | Collect the items for each advancement in turn | They appear in the TS tab in the order of the tree, each giving 10 experience | ITM-16, ITM-17 |
| AT-3 | Place a base on land, on water, and in a 4-block-wide gap | It faces the way you look; in the gap nothing happens and you keep the item | ITM-3, VEH-1 |
| AT-4 | Rename the item, place it, put in fuel, rockets and stone (in the misc chest), shrink the base, place it again | The name, electricity and all three chests are kept; the item's tooltip shows the four amounts | ITM-4, ITM-5, ITM-6, ITM-8, VEH-25, VEH-26 |
| AT-5 | Drive on land, at the surface, under water and in lava | About 21 blocks a second in air; 2/3 of that in water, half in lava; it stops almost at once | VEH-7, VEH-9, VEH-10 |
| AT-6 | Leave an empty base in the air, and one under water | One settles on the ground, the other floats up to the surface | VEH-8 |
| AT-7 | As the driver, tap and hold Sneak on the ground, in the air and at the surface. Come down with many short presses, and go on pressing after landing; tap again 2 seconds later. Land with Sneak held, and with auto-landing | A tap gets you off on the ground and at the surface. Holding does nothing on the ground, sinks in the air, and dives at the surface after half a second. Nothing gets you off while landing or within 2 seconds of it, and a message says to wait | PAS-21, CLI-6, CLI-7, CLI-8 |
| AT-8 | Get off next to lava, on open water, and in a tight space | You land on safe ground, in the water beside the base, or stay in place | PAS-23 |
| AT-9 | Put 5 FB Fuel in an empty base; note the panel | 4 burn at once: 2,000 electricity, 1 fuel left. Driving 100 blocks in the air alone, without turning, uses about 100 | VEH-15, VEH-18, PNL-13 |
| AT-10 | Drive with 10 fuel or fewer, then with none until below 500 electricity | A yellow warning, then a red one, repeating every 10 seconds while driving but not while parked | VEH-19, VEH-20 |
| AT-11 | Use tickets on a pig, a villager, a horse, a squid and a Wither | The first three board, for one ticket each; the others are refused and the ticket is kept | ITM-9, ITM-10, PAS-9 |
| AT-12 | Load a horse, a camel, an iron golem and a ravager; look from outside; let them off | They shrink so that nothing sticks out through the walls, and get their size back | PAS-12, PAS-14, PAS-15 |
| AT-13 | Save and reload with mobs on board | They're still on board, still shrunk, and full-sized once off | PAS-14, PAS-15 |
| AT-14 | At night, sit on a base among zombies, then drive it through lava and under water | No damage, no fire, full air, monsters ignore you, and you see in the dark without flickering for at least a minute | PAS-16 to PAS-19 |
| AT-15 | Try to put stone, a shulker box, a bundle and a Floating Base in the fuel, rocket, misc and own chests, by hand and with shift-click | The misc chest takes only the stone, your own chests take everything, the others nothing | PNL-1, PNL-2, PNL-7, PNL-18 |
| AT-16 | Put items in chest 3, then open the panel of another base; die and look again | The items are there each time | PNL-3 |
| AT-17 | Put a hopper with fuel, rockets, stone and a shulker box above a base; then put one below it. Repeat the first with a full fuel chest | Fuel and rockets go to their chests, stone to the misc chest, and the shulker box stays; items come out rockets first, then fuel, then stone. With a full fuel chest, fuel stays in the hopper | PNL-14, PNL-15, PNL-18 |
| AT-18 | Fire in the open air at a distant block, straight ahead and to the side | The rocket leaves the mouth, turns, and hits exactly what was under the crosshair | RKT-7, RKT-10, RKT-12 |
| AT-19 | On the ground, 7 blocks from a wall in front: aim at the wall, along the wall, steeply up and steeply down; set `rocketClearance` to 0 and aim at the wall | Refused with the distance; fires; fires; refused; fires | RKT-3, RKT-4, RKT-5, CFG-2 |
| AT-20 | Fire without a rocket, with less than 20 electricity, without the sight, and by clicking fast | Two messages; nothing; at most one rocket every half second | RKT-2, RKT-6 |
| AT-21 | Fire backwards from a window seat, and into the sky | It passes through your own base without harm; in the sky it explodes after 3 seconds | RKT-13, RKT-16, RKT-19 |
| AT-22 | Watch a rocket from the side, and explode TNT next to where it lands | A green flame starts at the nozzle, never in front of it; the rocket's explosion is green and the TNT's isn't | RKT-22, RKT-24 |
| AT-23 | Hold Ctrl with the sight, then also the right button; repeat on foot | Ring crosshair, then 4 times zoom with slower turning; on foot, Ctrl + click attacks as usual | CLI-3, CLI-14, CLI-15, CLI-16 |
| AT-24 | Press Ctrl + L high up over land and over water; once with W held; once press W halfway | A soft landing on both; held W doesn't cancel it, a new press does | CLI-9, CLI-10, CLI-11, CLI-12 |
| AT-25 | Press Ctrl + I on board, in first and third person; get off | A green wireframe instead of the bus; back to normal after getting off | CLI-17, CLI-18 |
| AT-26 | Dive in a deep sea | No air bubbles, and a clear view as far as the render distance | CLI-19 |
| AT-27 | On a server, ride a base another player drives | Movement is smooth, your view turns with your window, and only they can steer | VEH-6, VEH-13, PAS-8 |
| AT-28 | Try to shrink a base with someone on board; let the driver leave | A message and no effect; the next player becomes the driver | ITM-7, PAS-2, PAS-4 |
| AT-29 | Let a mob off with a ticket by pointing at it through a window; click the base beside the mobs; repeat in Creative mode | It gets off for one ticket; a message and no boarding; no tickets used in Creative mode | ITM-11, ITM-12, ITM-13 |
| AT-30 | Fill all nine places and look at everyone from outside | Everyone stands or sits on their seat or carpet and faces the right way; a sixth player and a fifth mob can't board | PAS-1, PAS-3, PAS-5, PAS-6 |
| AT-31 | Try to mount a saddled horse that is on a base | Nothing happens | PAS-11 |
| AT-32 | Run out of electricity in the air, then in water | You can only sink in the air, and only rise in water; no driving or turning | VEH-11 |
| AT-33 | Teleport a base with passengers a long way within the same dimension | No electricity is used | VEH-16 |
| AT-34 | Open the panel with Ctrl + P and by sneaking and right-clicking; compare it with the layout; switch between all chests; walk away | Both ways open the fuel chest; the layout matches; it closes beyond 12 blocks | VEH-5, PNL-4 to PNL-13 |
| AT-35 | Turn off the game rule `tnt_explodes` and fire at a block; turn off `entity_drops` and shrink a base | The rocket disappears without exploding; the base disappears without an item | RKT-18, ITM-8 |
| AT-36 | Put sand or a wall against a base, set off TNT beside it, and let mobs walk into it | It doesn't move, break or lose anything | VEH-3, VEH-22 |
| AT-37 | Change each setting in the Mods screen, and with `/ts:cfg_set` on a server with players | Each takes effect, and the panel's gauge follows `gaugeFull` | CFG-1, CFG-2, CFG-3 |
| AT-38 | Drink a potion of Slowness and board. On board, in Survival mode, go near a Warden and an Elder Guardian, and have splash potions of Poison and of Healing thrown at you and at a mob on board. Get off and repeat | On board neither of you gets a harmful effect, Healing works, and the Slowness runs out normally. Off the base, the effects apply | PAS-24 |

## Known limitations

These are accepted, not defects to fix in a rebuild:

- The hitbox doesn't turn with the bus, so at an angle the bus's corners stick out of it.
- The ears cover the bottom corners of the upper windscreen.
- A calm Warden leaves the base by itself after about a minute and digs down. That's vanilla behaviour.
- An Elder Guardian's ghost still appears to players on board, with its sound, about once a minute. Vanilla shows it whether or not the effect was applied.
- The base sinks in lava without a driver, and lava fog isn't cleared.
- Wardens and piglins, which choose targets in their own way, haven't been checked against PAS-18. Several players at once on one server haven't been tested either.
- The cat bus is inspired by a Studio Ghibli character. That is fine for personal use, but matters if the mod is published.
