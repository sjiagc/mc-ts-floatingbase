# 6. Panel and storage

Previous: [Rockets](05-rockets.md) · [Contents](spec.md) · Next: [Client](07-client.md)

## Chests

**PNL-1.** Every chest has 54 slots (6 rows of 9). There are two kinds:

| Chests | Belong to | Take | Saved |
|---|---|---|---|
| Fuel chest | The base, shared by everyone | Only FB Fuel | On the base |
| Rocket chest | The base, shared by everyone | Only FB Rockets | On the base |
| Misc chest | The base, shared by everyone | Anything except the items in PNL-18 | On the base |
| Chests 1 to 9 | Each player | Anything | On the player |

**PNL-2.** The restriction applies when items are put in: by hand, by shift-click and by hoppers. It does not apply on loading, so other items already in a chest stay until someone takes them out. Fuel that isn't FB Fuel is never burned.

**PNL-3.** A player's chests work like an ender chest: the same items from every base, visible only to that player, kept on death, and untouched when a base is shrunk or lost. They are the player attachment `ts_floatingbase:player_chests`, with the keys `chest_00` to `chest_08`, each in vanilla's container format. They exist only on the server.

**PNL-18.** The misc chest refuses Floating Base items, bundles, and every item that vanilla keeps out of shulker boxes, such as shulker boxes themselves. **Why:** its contents are stored in the item of a shrunk base. Bases could otherwise be nested without limit, directly or inside a container, and the item's data would grow too big. Empty bundles are refused too, because a bundle can be filled while it lies in a slot.

## Panel behaviour

**PNL-4.** The panel opens on the fuel chest. It opens with Ctrl + P on board, for any player, or by sneaking and right-clicking a base.

**PNL-5.** It shows one chest at a time in a single grid, plus the player's inventory. Chests have these IDs: 0 the fuel chest, 1 the rocket chest, 2 the misc chest, 3 to 11 the player's chests 1 to 9.

**PNL-6.** Switching chests uses vanilla's menu button click with the chest ID as the button. Other IDs are refused. The server then resends the slots by itself.

**PNL-7.** Shift-click moves items between the chest shown and the inventory. From the chest they fill the inventory from its end. The restrictions in PNL-1 and PNL-18 must be checked here too, because vanilla's stack merging doesn't ask the slot.

**PNL-8.** The panel closes when the base is gone or the player is more than 12 blocks from it, whichever chest is shown.

**PNL-9.** The opening message carries the base's entity ID. The chest shown and the amount of FB Fuel are menu data slots. Electricity comes from the base entity on the client; if the client doesn't have the base loaded, the panel shows "?" and an empty gauge.

## Panel layout

All positions are in GUI pixels from the panel's top left corner. The panel is 240 × 238.

**PNL-10.** The parts are:

| Part | Position (x, y) | Size | Notes |
|---|---|---|---|
| Status column | 0, 16 | 68 × 222 | Grey panel with bevelled edges |
| Chest and inventory | 64, 16 | 176 × 222 | Vanilla's `generic_54` texture |
| Chest slots | 72, 34 | 9 × 6, 18 apart | |
| Inventory slots | 72, 155 | Vanilla's standard layout | |
| Tab n (1 to 9) | 72 + 16 (n − 1), 2 | 15 × 16 | Selected: starts at y = 0, 20 tall |
| "Electricity" | 6, 22 | | |
| Gauge | 20, 34 | 28 × 86 | |
| Electricity amount | Centred on x = 34, 124 | | Whole number with commas |
| "Fuel" | 6, 142 | | |
| FB Fuel icon | 8, 153 | 16 × 16 | |
| Fuel amount | 28, 157 | | "× " and the number |
| Fuel button | 4, 172 | 60 × 20 | Shows the fuel chest |
| Rocket button | 4, 193 | 60 × 20 | Shows the rocket chest |
| Misc button | 4, 214 | 60 × 20 | Shows the misc chest |
| Name of the chest shown | 72, 22 | | Fuel Chest, Rocket Chest, Misc Chest or Chest n |
| "Inventory" | 72, 144 | | |

**PNL-11.** The button of the chest shown is disabled. The selected tab is drawn on top of the chest texture so that it joins it; the others are drawn behind. Clicking a tab plays the button sound. A tab's click area is 16 wide and 16 tall, from y = 0.

**PNL-12.** The colours are:

| Use | Colour |
|---|---|
| Labels; number on the selected tab | `#404040` |
| Number on other tabs | `#2A2A2A` |
| Panel and selected tab | `#C6C6C6` |
| Other tabs | `#9E9E9E` |
| Light edge / dark edge / outline | `#FFFFFF` / `#555555` / `#000000` |
| Inside of the empty gauge | `#373737` |
| Gauge above 50% / above 20% / lower | `#3CB043` / `#E8C21A` / `#D03030` |

Texts have no shadow. Tab numbers are at y = 7, or 5 on the selected tab, centred on the tab.

- **Tabs** have a 1 px black outline at the top, left and right, and a 1 px light edge inside it at the top and left.
- **The status column** has a 1 px black outline and 2 px edges inside it: light at the top and left, dark at the bottom and right.
- **The gauge** has a 1 px dark edge at the top and left and a 1 px light edge at the bottom and right.

**PNL-13.** The gauge fills from the bottom, 2 px inside its edges, in proportion to electricity ÷ `gaugeFull` (2,000), at most full. Pointing at it shows a tooltip with the electricity and the full mark.

## Hoppers and pipes

**PNL-14.** Hoppers, droppers and other mods' pipes reach the base through NeoForge's item capabilities `Capabilities.Item.ENTITY` and `ENTITY_AUTOMATION`, from every side.

**PNL-15.** They see 162 slots: the rocket chest (0 to 53), the fuel chest (54 to 107), then the misc chest (108 to 161). They put only FB Rockets in the first, only FB Fuel in the second, and anything else that PNL-18 allows in the third. FB Rockets and FB Fuel never go into the misc chest this way, even when their own chest is full. They take out anything, in the order of the slots. They never reach players' chests, since they can't tell whose to use.

**PNL-16.** NeoForge's combined handler, when given an item without a slot, passes it to the first chest with room and skips the per-slot check. Insert slot by slot instead.

## Network messages

**PNL-17.** There are three messages, all from client to server and all empty. The protocol version is `3`. It also goes up when the chest IDs in PNL-5 change, so that an old client can't open the wrong chest. The server checks each again and ignores it when it doesn't apply.

| Message | Sent when | The server |
|---|---|---|
| `open_panel` | Ctrl + P on a base | Opens the panel, if the player is on a base |
| `get_off` | The driver taps Sneak ([CLI-8](07-client.md#sneak)) | Lets the player off, if it's safe ([PAS-21](04-passengers.md#getting-off)) |
| `fire_rocket` | Ctrl + left click with an FB Sight on a base | Fires, if allowed ([RKT-2](05-rockets.md#firing)) |

Everything else uses vanilla's own mechanisms: entity data, menu data and buttons, and vehicle movement.
