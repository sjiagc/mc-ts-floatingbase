# 5. Panel and storage

Previous: [Rockets](04-rockets.md) · [Contents](design.md) · Next: [Client](06-client.md)

## Chests

| Class | Role |
|---|---|
| [FbInventory](../../src/main/java/ts/mc/fb/entity/FbInventory.java) | One chest of a base, around a `SimpleContainer`. Its `stillValid` checks that the base is there and near ([PNL-8](../spec/06-panel.md#panel-behaviour)) |
| [FbFuelInventory](../../src/main/java/ts/mc/fb/entity/FbFuelInventory.java) | Adds `countFuel` and `deductFuel` |
| [FbPlayerChests](../../src/main/java/ts/mc/fb/entity/FbPlayerChests.java) | A player's nine chests, saved through `ValueIOSerializable` as an attachment with `copyOnDeath` ([PNL-3](../spec/06-panel.md#chests)) |

`FbEntity.getChest` returns only the base's three chests and throws for any other ID.

## The menu

[FbPanelMenu](../../src/main/java/ts/mc/fb/menu/FbPanelMenu.java) has one 54-slot grid backed by the private class `SwitchableContainer`:

```mermaid
flowchart LR
    slots[54 grid slots] --> sw[SwitchableContainer]
    sw -- server, ID 0 to 2 --> own[FbEntity.getChest]
    sw -- server, ID 3 to 11 --> pc[FbPlayerChests of the menu's player]
    sw -- client --> ci[clientItems: what the server sent]
```

- **Switching:** the client calls `clickMenuButton` itself and sends vanilla's button click ([PNL-6](../spec/06-panel.md#panel-behaviour)). The server switches its container, and vanilla's normal slot comparison resends what differs.
- **IDs:** the base's chests come first, so their IDs don't move if the number of player chests changes. `playerChest` and `playerChestNumber` convert between chest numbers and IDs.
- **Still valid:** it always asks the base's fuel chest, so a player's own chest closes with the panel too.
- **What a chest takes:** `accepts` is the single source for [PNL-1 and PNL-18](../spec/06-panel.md#chests). The slots use it in `mayPlace`, `quickMoveStack` checks it again, and `FbItemHandler` uses it for hoppers.
- **Data slots:** the selected chest and the fuel count. They travel as shorts, which is enough for 54 full stacks.
- **Opening:** `FbEntity.openPanel` writes the entity ID, and `forClient` looks the base up. The base can be null on a client that hasn't loaded it ([PNL-9](../spec/06-panel.md#panel-behaviour)).

## The screen

[FbPanelScreen](../../src/main/java/ts/mc/fb/client/gui/FbPanelScreen.java) takes its positions from the menu's `GRID_LEFT`, `GRID_TOP` and `INVENTORY_TOP`, so slots and drawing can't come apart ([PNL-10](../spec/06-panel.md#panel-layout)).

- **Drawing order** in `extractBackground`: other tabs, status column, chest texture, selected tab, gauge ([PNL-11](../spec/06-panel.md#panel-layout)).
- **Tabs** aren't widgets. `mouseClicked` finds the tab under the mouse with `tabAt`.
- **Buttons** are updated every tick, because the selected chest can also arrive from the server.

## Hoppers and pipes

[FbItemHandler](../../src/main/java/ts/mc/fb/entity/FbItemHandler.java) joins the three chests with NeoForge's `CombinedResourceHandler`, and `FbCommonEvents.onRegisterCapabilities` registers it for both item capabilities ([PNL-14](../spec/06-panel.md#hoppers-and-pipes)). Its own `accepts` applies the restriction per slot, and also keeps FB Fuel and FB Rockets out of the misc chest. The variant of `insert` without a slot is overridden to go through the slots one by one ([PNL-16](../spec/06-panel.md#hoppers-and-pipes)).

## Network messages

[FbNetwork](../../src/main/java/ts/mc/fb/network/FbNetwork.java) defines the three messages in [PNL-17](../spec/06-panel.md#network-messages) as empty records. Handlers run on the server's main thread and check the player's vehicle again. Raise `PROTOCOL_VERSION` when a message or a chest ID changes.
