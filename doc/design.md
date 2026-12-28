# TS Floating Base: design

This document describes how the TS Floating Base mod is built: what each part does, why it works that way, and what to keep in sync when changing it. For how to play, see the [user manual](user-manual.md).

## Overview

TS Floating Base adds one vehicle, a double-decker cat bus, and six items around it:

- **The base** (`ts:fb` entity) floats on water, dives under it, and flies on electricity made by burning fuel. It seats 5 players on the upper deck and 4 mobs on the lower deck, and carries a fuel chest and a rocket chest. Each player has 9 more chests of their own, opened from any base. Players on board can fire FB Rockets while holding an FB Sight.
- **Floating Base** (`ts:fb` item) places a base. A base broken with the shrink ray turns back into this item, keeping its electricity and the contents of its fuel and rocket chests.
- **FB Fuel** (`ts:fb_fuel`) is burned for electricity.
- **FB Shrink Ray** (`ts:fb_shrink_ray`) is the only way to break a base.
- **FB Ticket** (`ts:fb_ticket`) loads a mob onto a base or lets it off, one ticket per use.
- **FB Rocket** (`ts:fb_rocket`, both an item and an entity) is a rocket shaped like a cat's paw, fired from the base (see [Firing rockets](#firing-rockets) and [FB Rocket](#fb-rocket)).
- **FB Sight** (`ts:fb_sight`), held in the main hand on a base, lets a player aim, zoom and fire rockets.

The mod is a port of an older Forge 1.16.3 mod to NeoForge for Minecraft 26.3, with the model redesigned as a cat bus.

## Versions and build

| | |
|---|---|
| Mod version | 1.0.0-26.3 (`mod_version` in `gradle.properties`; the jar is `ts-mc-floatingbase-1.0.0-26.3.jar`) |
| Minecraft | 26.3 |
| NeoForge | 26.3.0.100 (pinned in `gradle.properties`) |
| Java | 25 |
| Build plugin | ModDevGradle (`net.neoforged.moddev`), Gradle 9.2.1 |
| ts-common | 1.0.0-26.3 (`ts_mc_common_version` in `gradle.properties`), a required mod on both client and server |

**ts-common** is a separate library mod in `D:\develop\games\mc\mc-ts-common`. Its `./gradlew publish` puts its jar in `D:\develop\games\mc\mvn-repo`, the Maven repository the TS mods share, and this build takes it from there (the `maven` repository `../mvn-repo` in `build.gradle`). After changing ts-common, publish it again, then rebuild this mod. `neoforge.mods.toml` declares it as a required dependency, so the game refuses to start without it.

Useful Gradle tasks:

| Task | What it does |
|---|---|
| `./gradlew build` | Builds `build/libs/ts-mc-floatingbase-<version>.jar` |
| `./gradlew runClient` | Starts the game with the mod |
| `./gradlew runServer` | Starts a dedicated server (game directory `run/`) |
| `./gradlew runGameTestServer` | Starts a headless server that runs game tests, then exits |
| `./gradlew runData` | Regenerates `src/generated/resources` (see [Data generation](#data-generation)) |

## IDs and namespaces

The mod ID is `ts_floatingbase`. The items, the entity, the recipes and the advancements use a second namespace, `ts`, set in `FloatingBase.ITEM_NAMESPACE`. Everything else stays in `ts_floatingbase`.

| Namespace | IDs |
|---|---|
| `ts` | Items `fb`, `fb_fuel`, `fb_shrink_ray`, `fb_ticket`, `fb_rocket`, `fb_sight`; entities `fb`, `fb_rocket`; particles `fb_rocket_explosion`, `fb_rocket_explosion_emitter`; a recipe and an advancement named after each item; all textures (`assets/ts/textures`) and item models (`assets/ts/models`, `assets/ts/items`) |
| `ts_floatingbase` | Menu `panel`, creative tab `fb`, data component `stored_base`, player attachment `player_chests`, payloads `open_panel`, `get_off` and `fire_rocket`, key category `fb`, model layer, config file, translations |

Two details follow from this split:

- **Recipes are in `ts`,** named after the item they make: `ts:fb`, `ts:fb_fuel`, `ts:fb_shrink_ray`, `ts:fb_ticket`, `ts:fb_rocket` and `ts:fb_sight`, with recipe-book groups of the same names. `FbRecipeProvider.id` sets each ID explicitly, and `FbAdvancements` uses the same method for the recipes it unlocks, so the two can't drift apart. Their recipe-book unlock advancements are generated in `ts` too (`ts:recipes/<category>/<name>`), and so are the story advancements (`ts:fb`, `ts:fb_fuel`, `ts:fb_shrink_ray`, `ts:fb_ticket`, `ts:fb_rocket`, `ts:fb_sight`, named after their items like the recipes, with translation keys `advancements.ts.<name>.*`). They're saved as ts-common's `ts:crafting_shaped` so they show in the recipe book's TS tab (see [TS tabs](#ts-tabs-ts-common)).

## Code layout

Everything is under `src/main/java/ts/mc/fb`.

| Package / class | Responsibility |
|---|---|
| `FloatingBase` | Mod entry point: registers items, data components, entities, creative tab, menu, payloads and the config |
| `FloatingBaseClient` | Client entry point: config screen, menu screen, renderer and model layer |
| `FbConfig` | Synced settings (see [Configuration](#configuration)) |
| `FbCommonEvents` | Capabilities, dismount rule, passenger safety (damage, visibility, targeting) |
| `setup/` | Registrations: `FbItems`, `FbEntities`, `FbMenus`, `FbDataComponents`, `FbCreativeTabs`, `FbAttachments`, `FbParticles` |
| `entity/FbEntity` | The base: movement, electricity, passengers, saving, damage, dismounting |
| `entity/FbRocketEntity` | The FB Rocket in flight |
| `entity/FbInventory`, `FbFuelInventory` | One 54-slot chest each; the fuel chest also counts and burns fuel |
| `entity/FbFuelWarning` | Low-fuel warnings for the driver and passengers |
| `entity/FbPlayerChests` | A player's own chests 1 to 9, saved on the player |
| `entity/FbItemHandler` | The rocket and fuel chests as one item handler for hoppers and pipes |
| `setup/FbAttachments` | The `player_chests` data attachment |
| `item/FbItem` | Places a base; tooltip for a shrunk base |
| `item/FbTicketItem` | Loads and unloads mobs |
| `menu/FbPanelMenu` | Control panel menu: one switchable chest grid plus synced status |
| `network/FbNetwork` | The `open_panel`, `get_off` and `fire_rocket` payloads |
| `client/` | Key bindings, input hooks, immersive view, panel screen, renderer and model |
| `data/` | Data generators: recipes, advancements, item models, translations |

## The base entity

`FbEntity` extends `Entity` directly, not a vanilla vehicle class, because its movement and seating don't fit any of them.

### Size and model coordinates

The entity is registered as `sized(5.0, 4.625)`: a 5 × 5 block square from above, 4.625 blocks tall, ¼ block above the roof. Minecraft entity hitboxes are always square from above and never rotate. The bus is as wide as the hitbox, measured across its paws and ears; the body itself is 4.25 blocks wide. The short tail and the last pair of paws stick out ⅛ block at the back.

The drawing shows the size of each deck, the windows, seats and paws, and the hitbox as a red dashed line. It's a snapshot of the model in `gen_catbus.py`, so it needs redrawing when the model changes.

[![Dimensions of both decks, the outside and the paws](fb-dimensions.svg)](fb-dimensions.svg)

The model uses vanilla entity-model conventions: 16 units per block, ground at y = 24, y growing downwards, and the front facing −z. Passenger offsets in `FbEntity` use a different frame: x is forward and z is sideways, in blocks. The two must agree (see [Keeping things in sync](#keeping-things-in-sync)).

### Movement and authority

Movement follows vanilla's client-authoritative vehicle model:

- **Driver present:** the driving player's client simulates movement (`isLocalInstanceAuthoritative()`), and the server accepts the resulting position packets. `drive()` reads the driver's forward and strafe input (`zza`, `xxa`) plus the rise and sink flags set by the key bindings, and turns them into motion and turning.
- **Water and lava:** `drive()` scales all the driver's movement (forward, backward, turning, rising and sinking) by `speedMultiplier()`: 1/1.5 in water, 1/2 in lava, 1 elsewhere. "In water" is `isInWater()`, so floating at the surface counts too; touching both counts as lava. It doesn't apply when nobody is driving.
- **No driver:** the server simulates. `updateMotion()` floats the base up to the water surface, or lets it settle onto the ground.
- **Momentum:** each tick the previous motion is multiplied by 0.05, so the base stops quickly when input stops.
- **No electricity:** no driving or turning. In water the base can still rise, on land it can still sink.
- **Interpolation:** on other clients (passengers, other players), movement is smoothed with `LinearInterpolationHandler` over 10 steps. Plain entities default to no interpolation, which made the base jump.
- **Flying vehicle:** `isFlyingVehicle()` returns true, so the server doesn't kick the driver for "floating a vehicle too long".
- **Step height:** `maxUpStep()` is 0.9999, just under a block.

### Electricity

Electricity is synced entity data (`DATA_ELECTRICITY`), so clients can show it without extra packets.

- **Recharging:** each server tick, if electricity is below `rechargeBelow`, the base burns up to `fuelBurnBatch` FB Fuel from the fuel chest, adding `fuelElectricity` per item.
- **Spending:** each server tick, the base is charged for how far it moved and turned since the previous tick: (blocks moved + degrees turned ÷ 5) × number of passengers ÷ `speedMultiplier()`. So the same distance costs 1.5 times as much in water and twice as much in lava, while a second of driving costs the same everywhere. Measuring position changes on the server works whether the client or the server moved the base.
- **Fuel warnings:** when the fuel chest holds `LOW_FUEL` (10) FB Fuel or fewer, `FbFuelWarning` shows a message above the hotbar: yellow with the fuel left, or red with the electricity left when there's no fuel and electricity is at `LOW_ELECTRICITY` (500) or less. There are five triggers:
  - a player boards as the driver. This waits 3 seconds, because vanilla's dismount hint is in the same place until then;
  - a passenger becomes the driver because the driver left;
  - the base burns fuel;
  - the red condition becomes true;
  - the base is using electricity and the last warning was `REPEAT_TICKS` (10 seconds) ago or more. A parked base uses none, so it doesn't repeat.

  The last three go to everyone on board, the first two only to the driver.
- **Teleports are free:** `teleportSetPosition` and `teleportTo` reset the starting point, so the next tick measures from the new position. A dimension change creates a fresh entity, which starts without a starting point.

### Passengers and seats

Passengers are split into two kinds: players, and everything else ("mobs"). Each kind has its own seat list, and a passenger's seat is its index among passengers of its kind, in boarding order (`seatIndex`).

| Kind | Seats | Placement (forward, height, side) |
|---|---|---|
| Players | 5, upper deck | Driver (1.25, 2.2, 0); two at (0, 2.2, ±1.0) and two at (−1.5, 2.2, ±1.0), facing the side windows |
| Mobs | 4, lower deck | Front pair (1.0, 0.5625, ±0.875) facing forwards; back pair (−1.0, 0.5625, ±0.875) facing backwards |

Notes on the seating rules:

- **The driver** is the first passenger, if it's a player (`getControllingPassenger`).
- **Attachment points:** `getPassengerAttachmentPoint` adds back the passenger's own vehicle attachment point, so the offsets above are where the passenger's feet go.
- **Facing:** `seatFacing` gives the way each seat faces: the driver's forwards, the other players' towards the side window next to them, and the mobs' places along the bus. Mobs are set to it every tick in `positionRider`. A player's body is set to it too, while their view is their own, clamped to ±105° from it like in a boat.
- **Window seats' view:** each player's own client decides where they look, so `turnViewWithWindow` runs only there. It turns the view to the window when the player sits down, then along with the window when the base turns or the player moves to another window seat. It compares with the last facing (`lastWindowFacing`) instead of reacting to `addPassenger`, because the client removes and re-adds all passengers whenever anyone gets on or off.
- **Window seats' position:** 1 block to the side, which leaves room for sitting players' legs. Each side window has one seat next to it; if the posts move in `gen_catbus.py`, check the seats too.
- **Capacity:** limited by `maxPlayerPassengers` and `maxOtherPassengers`, and by the seat lists. The model has exactly 5 + 4 seats.
- **Which mobs fit:** `isAllowedPassengerMob` refuses players, water mobs, bosses (the `c:bosses` tag: the Ender Dragon, whose hitbox is made of parts that don't scale, and the Wither) and mobs in the vanilla `cannot_be_pushed_onto_boats` tag.
- **Big mobs are shrunk:** a mob taller than 1.9 blocks (`MAX_MOB_HEIGHT`) or wider than 1.1 (`MAX_MOB_WIDTH`) is scaled down on boarding, just enough to fit both. The lower deck is 2 blocks high inside, and the carpets take up 1/16 of that. The width limit is really about length: a mob's hitbox says nothing about how far its head reaches, and at this width horses, hoglins and ravagers keep their heads inside the walls. Camels and sniffers are longer for their width, so they get 0.9 (`MAX_LONG_MOB_WIDTH`).
  - **How:** `fitMob` puts a modifier (`ts_floatingbase:fit_in_base`) on vanilla's `scale` attribute, which changes the model and the hitbox and is synced to clients. It's checked again every second, since mobs can grow on board.
  - **Restoring:** `removePassenger` takes it off before vanilla looks for a dismount spot, so the spot has room for the full size. The modifier is transient, so it's never saved; loading a base re-adds its passengers, which shrinks them again.
- **Riders:** `canBoard` also refuses mobs that are riding something or carrying a rider. `FbCommonEvents` stops anyone mounting a mob that is on a base, since the rider would stick up through the upper floor.
- **No auto-boarding:** mobs board only with an FB Ticket. Bumping into a base just pushes them.

### Passenger safety

Handled in `FbCommonEvents` and `FbEntity.positionRider`:

- **No damage:** `LivingIncomingDamageEvent` is cancelled for any passenger, except damage tagged `bypasses_invulnerability` (the void, `/kill`), so a passenger can still be rescued or removed.
- **No fire:** flames on passengers are cleared every tick, so they don't keep burning after getting off.
- **Air:** while the base is in water, passengers' air is refilled every tick. The air bubbles would always be full, so `FbClientEvents` hides them while the player rides a base, by cancelling the HUD's `AIR_LEVEL` layer. `canBeRiddenUnderFluidType` returns true, so vanilla doesn't throw riders off underwater.
- **Clear view under water:** vanilla's water fog ends 24 blocks away at first and 96 blocks away after 30 seconds. While the player rides a base, `FbClientEvents` moves it out to the render distance's fog (`ViewportEvent.RenderFog`). The fog's colour and the water overlay are unchanged, and so is lava fog.
- **Night Vision:** every 200 ticks (10 seconds), players on board get Night Vision lasting 600 ticks (30 seconds), hidden and marked ambient; a player also gets it straight away when boarding (`addPassenger`). Vanilla makes Night Vision flicker in its last 200 ticks, so each refresh comes 200 ticks before that, which leaves room for server lag. `removePassenger` removes it when the player leaves, but only if it's ambient and no longer than 600 ticks, so a potion's Night Vision stays. A player whose own potion lasts longer than 600 ticks isn't refreshed, because vanilla would copy the hidden display flags onto the potion's effect.
- **Hidden from mobs:** `LivingVisibilityEvent` sets a passenger's visibility to 0 for any looking `Mob`, and `LivingChangeTargetEvent` stops mobs picking a passenger as a target. Every 10 ticks the base clears the target of any mob within 48 blocks that was already chasing one of its passengers, and calms neutral mobs.

### Dismounting

- **When players can get off:** only while the base is on the ground or at the water surface, and is neither in lava nor under water (`isSafeToDismount`). "At the surface" means water, including waterlogged blocks, at the base's position, with open space and no water 1.5 blocks above. "Under water" means water 1.5 blocks above the base's bottom; it blocks getting off even when the base rests on a lake or sea floor, and lava blocks it on a lava pool's floor, because a passenger put out there would no longer be protected.
- **Where the rule is enforced:** on the client, `FbClientEvents` clears the sneak input where getting off isn't allowed, so the client doesn't predict a dismount. For the driver, that held Sneak sets the base's sinking flag instead; a Sneak press used for sinking keeps being cleared until it's released, so landing with Sneak held doesn't drop the driver off. At the water surface the driver's Sneak is also held back: held for 10 ticks it starts sinking (diving), and a shorter tap sends the `get_off` payload when released, which the server honours only if `isSafeToDismount()`. "On the ground" uses `isResting()`, which also checks for collision just below the base, because `onGround()` isn't updated until the base moves, so a freshly placed base wouldn't count. On the server, `FbCommonEvents` cancels a sneaking player's dismount request. Other dismounts still go through: the base being removed, the player dying, teleporting or leaving.
- **Where passengers land:** `getDismountLocationForPassenger` searches for a safe spot just outside the base with vanilla's `DismountHelper.findSafeDismountLocation`, which requires a floor, room, and nothing dangerous such as lava or fire.
  1. Ground level all round first, then one block lower, then higher up to the base's top.
  2. At each level, the passenger's right, left, the corners, behind and ahead.
  3. If the base floats on open water: in the water beside it.
  4. Last resort: on top of the base if there's room, otherwise stay in place.

### Damage and breaking

The base can only be damaged by a player who is not on board and holds an FB Shrink Ray in the main hand. One hit removes it and, if `entity_drops` is on, drops a Floating Base item. While any player or mob is on board, the hit does nothing except show the player a message, because the passengers would be dropped where they are. Fall damage and pushing don't affect it, and it is fire immune.

### Firing rockets

Ctrl + left click from any player on board with an FB Sight in the main hand (`FbEntity.canFireRockets`) sends the `fire_rocket` payload, and the server calls `FbEntity.fireRocket`. It takes one FB Rocket from the rocket chest and launches it (see [FB Rocket](#fb-rocket)): straight ahead out of the mouth, with the player's line of sight at that moment (eye position and look vector) as its firing line.

- **Launch point:** the rocket's centre starts at the middle of the cat's grin, `MOUTH_OFFSET` in the passenger-offset frame: 38/16 blocks forward (the face's front, model z = −38) and (24 − 6.1)/16 blocks up (the grin's middle, model y = 6.1, from `paint_face_lower` in `gen_catbus.py`), rotated by the base's yaw. If the face or grin moves in the model, update the offset.
- **Clearance:** no solid block may be closer than `ROCKET_CLEARANCE`, 8 blocks (twice the explosion's radius), to the base's hitbox, except straight behind it. `isBehind` skips blocks that are entirely past the back end with no part past either side, using the hitbox's 5-block width for both, turned to the base's yaw. Everything else counts, including blocks behind but off to the side. `distanceToNearestBlock` measures it with `getBlockCollisions`, so what counts is what a rocket can hit: blocks with a collision shape, but not water, lava or plants. It protects the surroundings, not the base: the blast can't hurt passengers (see [Passenger safety](#passenger-safety)), and `FbEntity.ignoreExplosion` returns true, so explosions neither push nor damage a base.
- **Electricity:** a rocket costs `ROCKET_ELECTRICITY`, a flat 20 whatever the number of passengers. That's about one second of driving at full speed with one passenger (about 21).
- **Cooldown:** `ROCKET_COOLDOWN`, 10 ticks per base, counted from the last rocket in game time (`lastRocketFired`, not saved). Clicks during it are ignored without a message. `lastRocketFired` starts at −10 rather than `Long.MIN_VALUE`, which would overflow in `now - lastRocketFired` and block every rocket.
- **Order of checks:** sight, cooldown, rocket, electricity, clearance (last, because it looks at thousands of blocks). A request without the sight is ignored without a message, since the client only sends one when it's held. A refused click doesn't start the cooldown. No rocket, not enough electricity, or too little clearance gives the player an action-bar message.

### Saving, and carrying a base as an item

`addAdditionalSaveData` writes `electricity`, `fuelInventory` and `rocketInventory`, each chest through `ContainerHelper`. Players' chests 1 to 9 are saved on the players, not on the base (see [Storage](#storage-control-panel-and-automation)).

When a base is shrunk, the same data is written to a tag with `TagValueOutput` and stored on the item in the `ts_floatingbase:stored_base` data component, a `CustomData`. The component is persistent and also sent to clients, so moving the item around a creative inventory doesn't lose it, and so the tooltip can read it. Placing the item (`FbItem.use`) reads it back into the new base. The tooltip reads the raw tag: electricity, fuel count and rocket count.

## FB Rocket

`FbRocketEntity` extends vanilla's `Projectile`. `FbRocketEntity.launch(level, owner, centre, launchDirection, firingPoint, firingDirection)` fires one.

- **Flight:** `steer` sets the movement after each tick's move, in three steps, with no gravity or drag, in water too:
  1. **Turning:** it leaves towards the launch direction at `LAUNCH_SPEED` (0.45 blocks per tick, a tenth of `TOP_SPEED`) and keeps that speed while turning 9° a tick (180° a second) to the firing direction, the shortest way round. When the firing direction is straight backwards every way is equally short, so it goes round sideways.
  2. **Moving onto the firing line:** once it points in the firing direction, it speeds up evenly to 4.5 blocks per tick (90 blocks a second) over 10 ticks. At the same time it moves sideways, at a right angle to the line, at `LAUNCH_SPEED` until it's on the firing line. It keeps pointing in the firing direction.
  3. **Along the firing line:** straight on at top speed, so it hits what was under the crosshair. A target that's nearer than where it reaches the line is hit off-centre.
- **No saved step:** `steer` tells turning from the later steps by the speed along the firing direction, which is below `LAUNCH_SPEED` only while turning. So there's nothing extra to save or sync.
- **Slower than a driving base:** a base drives at about 21 blocks a second, so at full speed it overtakes a rocket that's still turning. That's harmless: the rocket passes through it (see **Its own base** below).
- **Same on both sides:** the firing line is synced entity data (`DATA_FIRING_DIRECTION` and `DATA_FIRING_POINT`), so clients steer the rocket themselves between the server's updates. The synced point is in floats, which are coarse far from the world's origin, so the server steers by its own exact `firingPoint`. A deflection sets the line to the new path.
- **Position is the centre:** `makeBoundingBox` puts the hitbox around the position instead of above it. `ProjectileUtil` traces blocks from the position, so the trace runs exactly along the firing line.
- **Movement:** it moves with `setPos` and checks its path with `ProjectileUtil`, so it never collides physically and can start inside the face.
- **Exploding:** on the first block or entity it hits, or after `LIFETIME` (60 ticks). The explosion has TNT's radius of 4, breaks blocks, and follows the `tnt_explodes` game rule. It's centred 0.1 blocks before the point of impact, so it isn't inside the block that was hit. It's green like the trail: `level.explode` is given the mod's own particles from `FbParticles`, vanilla's explosion puffs tinted by `FbRocketExplosionParticles`, so other explosions look as usual.
- **Its own base:** `canHitEntity` never lets it hit its owner's vehicle or anyone on it. Vanilla only guarantees that until the rocket has cleared them, and this one can curve back.
- **Out of range:** when its next position isn't entity-ticking, the rocket disappears without exploding. Otherwise it would freeze there, be saved with the chunk, and fly on when a player came near.
- **Drawing:** `FbRocketRenderer` scales the 21 px model to exactly 1 block and points it along its path. Projectiles' yaw and pitch have the opposite sign to other entities', so its transform differs from `FbRenderer`'s. `shouldRenderAtSqrDistance` draws it up to 160 blocks away; vanilla's rule would stop at about 29 for its size.

## Items

- **Floating Base** (`FbItem`) stacks to 1, because each item can carry a base's contents. Right-clicking a block or water surface places a base facing the player's direction, if it fits. Placement mirrors vanilla's `BoatItem`.
- **FB Fuel** and **FB Shrink Ray** are plain items; fuel stacks to 64 and the shrink ray to 1. Their behaviour lives in the fuel chest and in `FbEntity.hurtServer`.
- **FB Sight** is a plain item that stacks to 1. `FbEntity.canFireRockets` checks for it, on both sides: the server before firing, and the client for aiming, zooming and the key bindings.
- **FB Ticket** (`FbTicketItem`) stacks to 64 and is handled in `PlayerInteractEvent.EntityInteract`. That event fires before the target's own interaction, so the ticket works on villagers without opening their trade screen.
  - **On a mob that isn't aboard:** it boards the nearest base within 16 blocks that `canBoard` it. One ticket is used.
  - **On a mob that's aboard:** it gets off. One ticket is used.
  - **On the base itself:** a mob on the lower deck is inside the base's hitbox, so the game's crosshair always picks the base, never the mob. `mobInSight` traces the player's view ray through the base to the nearest mob passenger it hits. If none is hit, the player sees a message and doesn't board.
  - **Creative mode:** tickets aren't used up (`ItemStack.consume`). Failures keep the ticket.

## Storage, control panel and automation

- **The base's chests:** the fuel chest and the rocket chest are `FbInventory`s, each holding a 54-slot `SimpleContainer`. Its `stillValid` closes the menu if the base is gone or the player is more than 12 blocks away. `FbFuelInventory` adds counting and burning of FB Fuel. `FbEntity.getChest` returns only these two.
- **Players' chests 1 to 9:** `FbPlayerChests`, nine (`INVENTORY_COUNT`) 54-slot `SimpleContainer`s saved on the player as the `ts_floatingbase:player_chests` data attachment (`FbAttachments`). It's `ValueIOSerializable`, writing `chest_00` to `chest_08` through `ContainerHelper`, and `copyOnDeath`, so it survives death like an ender chest. It exists only on the server; the panel shows it through the menu.
- **Control panel menu:** `FbPanelMenu`, menu type `ts_floatingbase:panel`, opened by `FbEntity.openPanel`, always on the fuel chest. Two things open it: Ctrl+P while riding (the `open_panel` payload), and sneak + right-click on the base from outside (`FbEntity.interact`).
  - **One grid for all chests:** a single 54-slot grid backed by a `SwitchableContainer`. On the server it forwards to whichever chest is selected: the base's fuel or rocket chest, or the menu's player's `FbPlayerChests`. On the client it just holds what the server sends. Its `stillValid` always checks the base's fuel chest, so a player's own chest also closes when they move away from the base.
  - **Switching chests:** done with vanilla's menu button click (`clickMenuButton`). The button ID is the chest ID: 0 the fuel chest (`FUEL_CHEST`), 1 the rocket chest (`ROCKET_CHEST`), and 2 to 10 the player's chests 1 to 9 (`playerChest(n)` and `playerChestNumber(id)` convert). The base's own chests come first so their IDs don't move if the number of player chests changes. No custom packet is needed, and slot contents resync automatically.
  - **What each chest takes:** `FbPanelMenu.onlyItem` gives the one item the fuel chest (FB Fuel) and the rocket chest (FB Rockets) take; players' chests take anything. The grid's slots check it in `mayPlace`, and `quickMoveStack` checks it again because vanilla's `moveItemStackTo` tops up existing stacks without asking the slot. `FbItemHandler` uses the same method. Loading doesn't check, so other items in chests from older versions stay until a player takes them out.
  - **Synced status:** the selected chest and the fuel count are data slots. These are sent as shorts, which is enough for 54 × 64 fuel. Electricity comes from the entity, which the client finds by ID from the menu's opening data.
- **Panel screen:** `FbPanelScreen` is an `AbstractContainerScreen`. It draws vanilla's large-chest texture for the grid and inventory, a grey status column (gauge, fuel count, and the Fuel and Rocket buttons), and the tab row. The gauge's full mark is `gaugeFull`.
  - **Mouse buttons:** 26.3 uses SDL input, where the left mouse button is 1, not 0. Use `InputConstants.MOUSE_BUTTON_LEFT`.
- **Hoppers and pipes:** `FbItemHandler` combines the rocket chest (slots 0 to 53) and the fuel chest (54 to 107) for NeoForge's `Capabilities.Item.ENTITY` and `ENTITY_AUTOMATION`. Automation can't tell which player's chests 1 to 9 to use, so it doesn't reach them.
  - **Inserting:** rocket slots take only FB Rockets and fuel slots only FB Fuel. `CombinedResourceHandler.insert(resource, ...)` would hand the item to the first sub-handler with room without asking those per-slot checks, so `FbItemHandler` overrides it to go slot by slot through `insert(index, ...)`.

## Client

- **Renderer:** `FbRenderer` uses the standard upright transform (rotate 180° − yaw, scale −1, translate down 1.501) and the texture `ts:textures/entity/fb/fb.png`. When immersive view is on, the base's own passengers see a wireframe instead of the model: the lines in `FbWireframe`, in green (#00FF00). Other players still see the model.
- **Key bindings:** `FbKeyBindings` registers Rise (Space), Auto-land (Ctrl+L), Immersive view (Ctrl+I), Control panel (Ctrl+P), Fire Rocket (Ctrl + left click) and Zoom In While Aiming (Ctrl + right button) under the "Floating Base" category. Sinking has no binding of its own; it uses the vanilla Sneak key (see below). Rise and sink only set flags on the ridden base, which the driver's client reads in `drive()`. Ctrl+P sends the `open_panel` payload, and Ctrl + left click the `fire_rocket` payload. The two mouse bindings use their own key context, `WITH_SIGHT`, active only while riding a base with an FB Sight in the main hand: Ctrl is also vanilla's Sprint key, and NeoForge gives a Ctrl + click only to the Ctrl binding, so with `IN_GAME` a player sprinting on foot couldn't attack or use items.
- **Aiming:** `FbAiming` works while a player on a base, with an FB Sight in the main hand, holds Ctrl in first person.
  - **Crosshair:** it wraps vanilla's crosshair layer and draws `ts:hud/aim_crosshair` instead, with the same inverting pipeline. It checks for F1 (hidden HUD) itself, because vanilla's check is inside the wrapped layer.
  - **Zoom:** 4 times (`ZOOM`), through `ComputeFovModifierEvent`, so vanilla smooths it and the held item isn't zoomed. The modifier is worked out from the tangent of half the field of view, so it's 4 times on screen at any FOV setting.
  - **Mouse:** `CalculatePlayerTurnEvent` slows turning by the same factor.
- **Auto-land:** Ctrl+L toggles a flag on the base the local player drives. While it's on, `drive()` sinks at the normal sinking speed, slowing to 0.15 blocks per tick once ground, water or lava is within 1.5 blocks below (`isNearLandingSurface`) so it doesn't plunge into water, until `hasLanded()` (on the ground, or touching water or lava), or until the driver presses Rise, Sink, or a driving or turning key (`updateAutoLanding`). Driving keys already held when auto-landing started don't count until they're released, so holding W while pressing Ctrl+L doesn't cancel it at once. The base records whether it touched down, so `FbKeyBindings` can say "Landed" or "Auto-landing cancelled". With Ctrl held, NeoForge's `KeyMappingLookup` gives the L press only to Ctrl-modified bindings, so vanilla's Advancements key (plain L) doesn't also fire. (The binding was Ctrl+S, renamed from `key.ts_floatingbase.auto_land` to `auto_landing` so saved options don't keep the old key. Ctrl+S needed the backward input ignored while held, because NeoForge also reported S as held.) Only the driver's client simulates movement, so this needs no network message.
- **Client state:** `FbClientState` holds the immersive-view flag, which isn't saved and turns off on dismount, and helpers for the ridden base.

### TS tabs (ts-common)

The mod's recipes show in the crafting recipe book's TS tab, which comes from the library mod **ts-common** (mod ID `ts_common`, project `D:\develop\games\mc\mc-ts-common`). ts-common owns the tab, the `ts:ts` category and icon item, and the `ts:crafting_shaped` recipe type, and documents how they work in its README. This mod only saves its recipes through ts-common's `TsRecipeOutput` in `FbRecipeProvider`, so they're generated as `ts:crafting_shaped`.

The advancements are a branch of ts-common's TS tab in the Advancements screen too. `FbAdvancements` makes "Floating base" a child of ts-common's root `ts:root` (`.parent(TsAdvancements.root())`) instead of a root of its own, so it has no tab or background of its own. ts-common's root is earned on joining a world, so the tab is always there, and it owns the tab background `ts:background/advancement`.

## Networking

There are three custom payloads, all from client to server with no data:

- `ts_floatingbase:open_panel`: Ctrl+P sends it, and the server opens the panel if the player is riding a base.
- `ts_floatingbase:get_off`: a driver's short tap of Sneak at the water surface. The server makes the player get off if `isSafeToDismount()`.
- `ts_floatingbase:fire_rocket`: Ctrl + left click sends it, and the server fires a rocket from the base the player is riding (see [Firing rockets](#firing-rockets)).

Everything else uses vanilla mechanisms:

- entity data for electricity;
- menu data slots and button clicks for the panel;
- vehicle movement packets for driving.

The payload protocol version is `"2"`. Bump it if a payload changes.

## Configuration

`FbConfig` is a `SYNCED` config: `config/ts_floatingbase-synced.toml`, overridable per world in the world's `syncedconfig` folder. The server sends its values to clients when they join, which matters because clients use some of them, such as the turn speed and the gauge's full mark. It is editable in game from the Mods screen.

| Key | Default | Range |
|---|---|---|
| `fuelElectricity` | 500 | 1 to 1,000,000 |
| `fuelBurnBatch` | 4 | 1 to 64 |
| `rechargeBelow` | 100 | 0 to 1,000,000 |
| `turnSpeed` | 3.0 | 0 to 45 (degrees per tick) |
| `maxPlayerPassengers` | 5 | 1 to 5 |
| `maxOtherPassengers` | 4 | 0 to 4 |
| `gaugeFull` | 2000 | 1 to 1,000,000 |

Seat limits can't go above the model's 5 + 4 seats.

## Data generation

Recipes, advancements, item models and translations are generated, not hand-written. `FbDataGenerators` hooks them in:

- **Recipes and advancements** are data-pack registry entries in 26.3. They're added in `GatherDataRegistryEntriesEvent` through `FbRecipeProvider` and `FbAdvancements`, with `gatherFor(MODID, ITEM_NAMESPACE)`: the generator only writes entries in the namespaces it's given, and by default that's just the mod ID, which would silently drop the `ts` recipes. Each recipe also gets a recipe-book unlock advancement with the same condition as its story advancement.
- **Item models and translations** are regular providers, `FbModelProvider` and `FbLanguageProvider`, in `GatherDataEvent.Client`. The model provider is created for the `ts` namespace.

After changing any of them, run `./gradlew runData` and commit the changes under `src/generated/resources`. Don't edit the generated JSON by hand; `runData` overwrites it.

## Art pipeline

Textures and the base model are produced by Python scripts in `tools/catbus`. They need only the standard library, since they write their own PNGs.

- **`gen_catbus.py`** defines every part of the bus as a box in `PARTS`. It lays out and paints the texture (`assets/ts/textures/entity/fb/fb.png`, 512 × 1024) and writes `client/render/FbModel.java` and `client/render/FbWireframe.java`, the wireframe for immersive view.
  - **To change the model:** edit the script and run `python tools/catbus/gen_catbus.py` from the project root. Don't edit `FbModel.java` or `FbWireframe.java` by hand.
  - **Ears:** triangles defined by the three corners in `EAR_TRIANGLE`, built from 1-pixel rows.
  - **Paws:** six per side, with the end paws lined up with the nose and the tail tip.
  - **Seats and carpets:** drawn where the passenger offsets put the passengers.
- **`gen_fb_icon.py`** draws the 16 × 16 Floating Base icon: the bus's face as seen from the front of the model, in the model's colours. The pixels are a character map in `ICON`, one letter per colour.
- **`gen_ticket_icon.py`** draws the 16 × 16 FB Ticket icon.
- **`gen_sight_icon.py`** draws the 16 × 16 FB Sight icon, a character map in `ICON`.
- **`gen_rocket.py`** makes everything for the FB Rocket: the texture (64 × 64), `client/render/FbRocketModel.java` (don't edit it by hand) the 16 × 16 item icon, and the 21 × 21 aiming crosshair. The model is boxes in `PARTS`, like the bus; the icon is a character map in `ICON`.
- **`gen_mod_icon.py`** builds the mod-list icon, `src/main/resources/ts_floatingbase.png` (`iconFile` in `neoforge.mods.toml`, with `iconBlur=false`). It puts the Floating Base item icon, scaled up 3 times, on a 48 × 48 canvas, adds ts-common's TS icon at its own size as a badge in the top-right corner, and scales the result up 5 times to 240 × 240. It reads the TS icon from ts-common's sources next to this project (`../mc-ts-common`), so run it again after either icon changes.

The FB Fuel and FB Shrink Ray icons are plain PNGs carried over from the old mod. (The advancement tab background, also from the old mod, is now in ts-common.)

### Keeping things in sync

| If you change | Also change |
|---|---|
| Seat or carpet positions in `gen_catbus.py` | `PASSENGER_PLAYER_OFFSETS` / `PASSENGER_OTHER_OFFSETS` in `FbEntity` (model px ÷ 16; model −z is forward x) |
| The face or grin in `gen_catbus.py` | `MOUTH_OFFSET` in `FbEntity`, where rockets start |
| The bus's footprint | `sized(...)` in `FbEntities`, and the shadow radius in `FbRenderer` |
| The lower deck's size | `MAX_MOB_HEIGHT` / `MAX_MOB_WIDTH` / `MAX_LONG_MOB_WIDTH` in `FbEntity`; check in game that long mobs stay inside the walls |
| Number of seats | The seat lists, and the ranges of `maxPlayerPassengers` / `maxOtherPassengers` |
| Number of players' chests | `FbEntity.INVENTORY_COUNT` (also used by `FbPlayerChests` and the panel's tabs) |
| Any generated data | Run `./gradlew runData` |

## Testing

There are no permanent automated tests yet. Changes so far were checked in three ways:

- **Headless checks:** a temporary class listens for `ServerStartedEvent` on the game test server (`./gradlew runGameTestServer`). It sets up a scenario and logs results, then the class is deleted. Entities only exist in chunks whose entities are loaded, so force the chunk and wait about 40 ticks first. The game test server shuts down a few ticks after starting, so longer scenarios have to call `tick()` themselves. NeoForge fake players can't ride anything; use mobs as riders.
- **Screenshots:** a temporary client class plus a temporary `shot` run in `build.gradle` with `--quickPlaySingleplayer "<world>"`. It sets up a scene in a copy of a world and saves screenshots with `Screenshot.grab`.
- **Real clicks:** call `mc.gameMode.interact(...)` on `mc.hitResult`. Simulated key presses are ignored when the window isn't focused.

Turning the headless checks into permanent game tests would be a good next step.

## Known limitations

- **Hitbox:** square and not rotating, so its corners stick out when the bus is turned diagonally, and the bus's corners stick out of its sides. The tail and the last paws stick out ⅛ block at the back.
- **Ears:** they stand in front of the face and stick up past its top edge, so they cover the bottom corners of the upper deck's windscreen.
- **Mobs that pick targets unusually,** such as wardens and piglins, haven't been checked against the passenger-hiding rules in game.
- **Multiplayer:** checked with one client on a dedicated server; not with several players at once.
- **Lava:** the base doesn't float on lava; it sinks unless driven.
- **Copyright:** the cat bus look is inspired by a Studio Ghibli character. That's fine for personal use, but matters if the mod is ever published.
