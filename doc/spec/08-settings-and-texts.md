# 8. Settings and texts

Previous: [Client](07-client.md) · [Contents](spec.md) · Next: [Art](09-art.md)

## Settings

**CFG-1.** The mod has one NeoForge config of the type `SYNCED`: `config/ts_floatingbase-synced.toml`. A copy in a world's `syncedconfig` folder overrides it for that world. The server sends its values to players when they join. **Why:** clients need the turning speed and the gauge's full mark.

**CFG-2.** It has these settings, in this order and without sections. The descriptions are also the comments in the file.

| Key | Default | Range | Number | Description |
|---|---|---|---|---|
| `fuelElectricity` | 500 | 1 to 1,000,000 | Whole | Electricity produced by burning one Floating Base Fuel. |
| `fuelBurnBatch` | 4 | 1 to 64 | Whole | Maximum number of fuel items burned at once when the base recharges. |
| `rechargeBelow` | 100 | 0 to 1,000,000 | Whole | The base burns fuel whenever its electricity falls below this level. |
| `turnSpeed` | 3.0 | 0.0 to 45.0 | Decimal | How fast the base turns while A or D is held, in degrees per tick. |
| `maxPlayerPassengers` | 5 | 1 to 5 | Whole | Maximum number of players on one base. |
| `maxOtherPassengers` | 4 | 0 to 4 | Whole | Maximum number of non-player mobs on one base. |
| `gaugeFull` | 2,000 | 1 to 1,000,000 | Whole | Electricity shown as a full gauge on the control panel. More than this still shows as full. |
| `rocketClearance` | 8 | 0 to 16 | Whole | The base only fires rockets with no solid block closer than this many blocks on the side the player aims at. 0 turns this off. |

The passenger limits can't go above the number of seats in the model.

**CFG-3.** The settings can be changed in the game with the Config button in the Mods screen, using NeoForge's standard configuration screen. They can also be changed while the server runs, with the [commands of ts-common](https://github.com/sjiagc/mc-ts-common/blob/HEAD/doc/spec/spec.md#commands). So the mod reads a setting each time it needs it.

## Texts

**CFG-4.** The mod has English texts only (`en_us`). They are generated ([PLT-11](01-platform.md#data-generation)). The 67 texts are listed here with their full keys; other chapters shorten the message keys, for example `fuel.low` for `message.ts_floatingbase.fuel.low`. `%s` stands for a value, filled in from left to right.

### Items, entities and tab

| Key | Text |
|---|---|
| `entity.ts.fb` | Floating Base |
| `entity.ts.fb_rocket` | FB Rocket |
| `item.ts.fb` | Floating Base |
| `item.ts.fb_fuel` | FB Fuel |
| `item.ts.fb_rocket` | FB Rocket |
| `item.ts.fb_shrink_ray` | FB Shrink Ray |
| `item.ts.fb_sight` | FB Sight |
| `item.ts.fb_ticket` | FB Ticket |
| `itemGroup.ts_floatingbase` | Floating Base |

### Tooltip of a shrunk base

| Key | Text |
|---|---|
| `item.ts_floatingbase.fb.stored_electricity` | Electricity: %s |
| `item.ts_floatingbase.fb.stored_fuel` | Fuel: %s |
| `item.ts_floatingbase.fb.stored_misc` | Misc: %s |
| `item.ts_floatingbase.fb.stored_rockets` | Rockets: %s |

### Advancements

| Key | Text |
|---|---|
| `advancements.ts.fb.descr` | Make a floating base |
| `advancements.ts.fb.title` | Floating base |
| `advancements.ts.fb_fuel.descr` | Produce fuel for floating base |
| `advancements.ts.fb_fuel.title` | Fuel for floating base |
| `advancements.ts.fb_rocket.descr` | Make rockets shaped like a cat's paw |
| `advancements.ts.fb_rocket.title` | Rockets for floating base |
| `advancements.ts.fb_shrink_ray.descr` | Create light to break floating base to item |
| `advancements.ts.fb_shrink_ray.title` | Light to shrink floating base |
| `advancements.ts.fb_sight.descr` | Aim and fire rockets from floating base |
| `advancements.ts.fb_sight.title` | Sight for floating base |
| `advancements.ts.fb_ticket.descr` | Make tickets to take mobs on board floating base |
| `advancements.ts.fb_ticket.title` | Tickets for floating base |

### Panel

| Key | Text |
|---|---|
| `ui.ts_floatingbase.panel` | Floating Base Panel |
| `ui.ts_floatingbase.panel.chest` | Chest %s |
| `ui.ts_floatingbase.panel.electricity` | Electricity |
| `ui.ts_floatingbase.panel.electricity_tooltip` | Electricity: %s / %s |
| `ui.ts_floatingbase.panel.fuel` | Fuel |
| `ui.ts_floatingbase.panel.fuel_button` | Fuel |
| `ui.ts_floatingbase.panel.fuel_chest` | Fuel Chest |
| `ui.ts_floatingbase.panel.misc_button` | Misc |
| `ui.ts_floatingbase.panel.misc_chest` | Misc Chest |
| `ui.ts_floatingbase.panel.rocket_button` | Rocket |
| `ui.ts_floatingbase.panel.rocket_chest` | Rocket Chest |

### Key binds

| Key | Text |
|---|---|
| `key.category.ts_floatingbase.fb` | Floating Base |
| `key.ts_floatingbase.auto_landing` | Auto Land |
| `key.ts_floatingbase.fire_rocket` | Fire Rocket |
| `key.ts_floatingbase.immersive` | Toggle Immersive View |
| `key.ts_floatingbase.panel` | Open Control Panel |
| `key.ts_floatingbase.rise` | Rise |
| `key.ts_floatingbase.zoom` | Zoom In While Aiming |

### Messages

| Key | Text |
|---|---|
| `message.ts_floatingbase.auto_land.cancelled` | Auto-landing cancelled |
| `message.ts_floatingbase.auto_land.done` | Landed |
| `message.ts_floatingbase.auto_land.start` | Auto-landing: descending until the base touches ground or water |
| `message.ts_floatingbase.fire_rocket.no_power` | Not enough electricity to fire a rocket: %s needed, %s left |
| `message.ts_floatingbase.fire_rocket.no_rocket` | No FB Rockets in the rocket chest |
| `message.ts_floatingbase.fire_rocket.too_close` | Too close to blocks to fire a rocket: %s blocks away, %s needed |
| `message.ts_floatingbase.fuel.empty` | Out of fuel: %s electricity left |
| `message.ts_floatingbase.fuel.low` | Low fuel: %s FB Fuel left |
| `message.ts_floatingbase.get_off.tap` | To get off, tap Sneak instead of holding it |
| `message.ts_floatingbase.get_off.wait` | The base has just come down: wait a moment, then tap Sneak to get off |
| `message.ts_floatingbase.shrink.occupied` | Can't shrink a floating base with players or mobs on board |
| `message.ts_floatingbase.ticket.boarded` | %s boarded the floating base |
| `message.ts_floatingbase.ticket.cannot_board` | %s can't ride a floating base |
| `message.ts_floatingbase.ticket.got_off` | %s got off the floating base |
| `message.ts_floatingbase.ticket.no_base` | No floating base with a free seat for %s within 16 blocks |
| `message.ts_floatingbase.ticket.point_at_mob` | Point at a mob on the floating base to let it off |

### Settings screen

| Key | Text |
|---|---|
| `ts_floatingbase.configuration.fuelBurnBatch` | Fuel Burned at Once |
| `ts_floatingbase.configuration.fuelElectricity` | Electricity per Fuel |
| `ts_floatingbase.configuration.gaugeFull` | Gauge Full At |
| `ts_floatingbase.configuration.maxOtherPassengers` | Max Other Mobs |
| `ts_floatingbase.configuration.maxPlayerPassengers` | Max Players |
| `ts_floatingbase.configuration.rechargeBelow` | Recharge Below |
| `ts_floatingbase.configuration.rocketClearance` | Rocket Clearance |
| `ts_floatingbase.configuration.section.ts_floatingbase.synced.toml` | Floating Base Settings |
| `ts_floatingbase.configuration.section.ts_floatingbase.synced.toml.title` | Floating Base Settings |
| `ts_floatingbase.configuration.title` | Floating Base Settings |
| `ts_floatingbase.configuration.turnSpeed` | Turn Speed |
