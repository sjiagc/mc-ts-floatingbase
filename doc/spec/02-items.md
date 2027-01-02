# 2. Items and progression

Previous: [Platform](01-platform.md) · [Contents](spec.md) · Next: [The base](03-base.md)

## The items

**ITM-1.** The mod adds six items:

| Icon | Item | Name | Stack | Purpose |
|---|---|---|---|---|
| <img src="images/icons/fb.png" width="48" alt="Floating Base icon"> | `ts:fb` | Floating Base | 1 | Places a base |
| <img src="images/icons/fb_fuel.png" width="48" alt="FB Fuel icon"> | `ts:fb_fuel` | FB Fuel | 64 | Burned for electricity ([VEH-18](03-base.md#electricity)) |
| <img src="images/icons/fb_shrink_ray.png" width="48" alt="FB Shrink Ray icon"> | `ts:fb_shrink_ray` | FB Shrink Ray | 1 | Turns a base back into an item |
| <img src="images/icons/fb_ticket.png" width="48" alt="FB Ticket icon"> | `ts:fb_ticket` | FB Ticket | 64 | Loads and unloads mobs |
| <img src="images/icons/fb_rocket.png" width="48" alt="FB Rocket icon"> | `ts:fb_rocket` | FB Rocket | 64 | Ammunition ([Rockets](05-rockets.md)) |
| <img src="images/icons/fb_sight.png" width="48" alt="FB Sight icon"> | `ts:fb_sight` | FB Sight | 1 | Needed in the main hand to aim, zoom and fire |

Fuel, shrink ray, rocket and sight have no behaviour of their own when used. None of the items has durability.

**ITM-2.** The creative tab "Floating Base" has the Floating Base as its icon, sits after vanilla's Combat tab, and lists the items in this order: Floating Base, FB Fuel, FB Shrink Ray, FB Ticket, FB Rocket, FB Sight.

## Placing a base

**ITM-3.** Using the Floating Base item traces the player's view against blocks and any fluid, including flowing fluid.

1. If it hits nothing, do nothing (pass).
2. If the player's eyes are inside another entity that can be picked, do nothing (pass). Look for such entities in the player's hitbox, extended 5 blocks along the view and grown by 1.
3. Otherwise put a new base at the exact point that was hit, with the player's yaw.
4. If the base's hitbox, shrunk by 0.1 on every side, collides with anything, fail without a message.
5. On the server, add the base, send the `ENTITY_PLACE` game event and use up one item (not in Creative mode).
6. Count the use in the player's statistics.

**ITM-4.** A custom name on the item becomes the base's name. Contents stored on the item are restored to the base ([VEH-26](03-base.md#saving)).

**ITM-5.** An item with stored contents shows four grey tooltip lines: electricity (whole number, thousands separated by commas), the number of FB Fuel in the fuel chest, the number of FB Rockets in the rocket chest, and the number of items in the misc chest. An item without stored contents shows none.

## Shrinking a base

**ITM-6.** The base breaks only when hit by a player who isn't on board and holds an FB Shrink Ray in the main hand. One hit is enough. Everything else has no effect, in Creative mode too: other damage sources, other items, and players on board.

**ITM-7.** If any player or mob is on board, the base doesn't break, and the player sees the `shrink.occupied` message. **Why:** passengers would be dropped where they are, perhaps high up or in lava.

**ITM-8.** A broken base disappears and drops one Floating Base item with its contents stored. If the game rule `entity_drops` is off, it drops nothing and the contents are lost.

## FB Ticket

**ITM-9.** The ticket is handled before the target's own interaction, so it doesn't open a villager's trades. A click with a ticket on a mob or a base is always used up by the ticket, so a player never boards with it. Clicks on players are ignored.

**ITM-10. Loading.** Right-clicking a mob that isn't on a base:

1. If this kind of mob can't ride ([PAS-9](04-passengers.md#which-mobs-can-ride)) or it's already riding something, show `ticket.cannot_board`.
2. Otherwise find the nearest base within 16 blocks of the mob that it can board now ([PAS-10](04-passengers.md#which-mobs-can-ride)). If there's none, show `ticket.no_base`.
3. Otherwise the mob boards, one ticket is used up, and `ticket.boarded` shows. If boarding is prevented after all, show `ticket.cannot_board` and keep the ticket.

**ITM-11. Unloading.** Right-clicking a base lets off the mob the player is pointing at. Mobs on board are inside the base's hitbox, so the game always reports the base as the target. Trace the player's view, for the player's entity reach plus the base's width, against each mob passenger's hitbox grown by 0.1, and take the nearest hit. If there's none, show `ticket.point_at_mob`.

**ITM-12.** A mob let off uses up one ticket and shows `ticket.got_off`. It is put down by the same rules as a player ([PAS-23](04-passengers.md#where-passengers-are-put)). This also applies if the click does reach the mob directly.

**ITM-13.** In Creative mode, tickets aren't used up.

## Recipes

**ITM-14.** Each item has one shaped recipe that makes one item, saved through ts-common as `ts:crafting_shaped`. The recipe book group is the item's ID.

| Result | Pattern | Ingredients | Category | Unlocked by having |
|---|---|---|---|---|
| Floating Base | `gDg` / `DiD` / `gDg` | g Block of Gold, D Block of Diamond, i Block of Iron | Transportation | A Block of Diamond, of Iron and of Gold |
| FB Fuel | `·R·` / `ClC` / `CCC` | R Redstone Dust, l Lapis Lazuli, C Coal | Misc | Floating Base |
| FB Shrink Ray | `·L·` / `lRl` / `·f·` | L Copper Lantern, l Lapis Lazuli, R Redstone Dust, f FB Fuel | Tools | FB Fuel |
| FB Ticket | `pep` / `pdp` / `pep` | p Paper, e Emerald, d Diamond | Transportation | Floating Base |
| FB Sight | `C·C` / `GDG` / `IRI` | C Block of Copper, G Block of Gold, D Block of Diamond, I Block of Iron, R Block of Redstone | Combat | FB Fuel |
| FB Rocket | `T` / `F` | T TNT, F Firework Rocket | Combat | FB Sight |

`·` is an empty slot. The Copper Lantern and Block of Copper must be the unweathered, unwaxed ones.

**ITM-15.** Every recipe also has the usual recipe book unlock, `ts:recipes/<category>/<name>`, with the condition in the last column.

## Advancements

**ITM-16.** There are six advancements in the TS tab, all under ts-common's `ts:root`:

```
ts:root (ts-common)
└─ ts:fb                  Floating base
   ├─ ts:fb_fuel          Fuel for floating base
   │  ├─ ts:fb_shrink_ray Light to shrink floating base
   │  └─ ts:fb_sight      Sight for floating base
   │     └─ ts:fb_rocket  Rockets for floating base
   └─ ts:fb_ticket        Tickets for floating base
```

**ITM-17.** Each one has its own item as the icon, is an ordinary task, shows a toast, is announced in chat and isn't hidden. It is earned by having the items in the last column of the recipe table, gives 10 experience, and unlocks its item's recipe. All have a single criterion, named `floatingbase`.
