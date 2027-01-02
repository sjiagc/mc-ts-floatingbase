# 1. Code structure

[Contents](design.md) · Next: [The base](02-base.md)

## Packages

| Package | Contents | Loaded on |
|---|---|---|
| `ts.mc.fb` | Entry points [FloatingBase](../../src/main/java/ts/mc/fb/FloatingBase.java) and [FloatingBaseClient](../../src/main/java/ts/mc/fb/FloatingBaseClient.java), [FbConfig](../../src/main/java/ts/mc/fb/FbConfig.java), [FbCommonEvents](../../src/main/java/ts/mc/fb/FbCommonEvents.java) | Both, except `FloatingBaseClient` |
| `setup` | One class per kind of registration | Both |
| `entity` | The base, the rocket, their chests and the fuel warning | Both |
| `item` | The two items with behaviour of their own | Both |
| `menu` | The panel's menu | Both |
| `network` | Messages to the server | Both |
| `client` | Input, HUD, client state; `client.gui` and `client.render` below it | Client only |
| `data` | Data generators | Only in `runData` |

`FbEntity` holds the driving client's logic as well, in `drive`, because that code needs the entity's private state. It uses only classes that exist on a server.

## Entry points

`FloatingBase` runs on both sides. It registers every `DeferredRegister` in `setup`, the network messages and the config.

`FloatingBaseClient` runs on the client only (`dist = Dist.CLIENT`). It registers the config screen, the panel's screen, both model layers, both renderers and the particles.

Other classes subscribe to events themselves with `@EventBusSubscriber`. Those that touch client classes are marked `value = Dist.CLIENT`, so a dedicated server never loads them.

## Registration

There are two namespaces ([PLT-7](../spec/01-platform.md#namespaces-and-ids)): `FloatingBase.MODID` and `FloatingBase.ITEM_NAMESPACE`.

| Class | Registers | Namespace |
|---|---|---|
| [FbItems](../../src/main/java/ts/mc/fb/setup/FbItems.java) | The six items | `ITEM_NAMESPACE` |
| [FbEntities](../../src/main/java/ts/mc/fb/setup/FbEntities.java) | Base and rocket, with their sizes ([PLT-8](../spec/01-platform.md#namespaces-and-ids)) | `ITEM_NAMESPACE` |
| [FbParticles](../../src/main/java/ts/mc/fb/setup/FbParticles.java) | The green explosion ([PLT-9](../spec/01-platform.md#namespaces-and-ids)) | `ITEM_NAMESPACE` |
| [FbMenus](../../src/main/java/ts/mc/fb/setup/FbMenus.java) | The panel | `MODID` |
| [FbCreativeTabs](../../src/main/java/ts/mc/fb/setup/FbCreativeTabs.java) | The creative tab | `MODID` |
| [FbDataComponents](../../src/main/java/ts/mc/fb/setup/FbDataComponents.java) | `STORED_BASE`, the contents of a shrunk base | `MODID` |
| [FbAttachments](../../src/main/java/ts/mc/fb/setup/FbAttachments.java) | `PLAYER_CHESTS`, a player's own chests | `MODID` |

## The entities and their helpers

```mermaid
classDiagram
    Entity <|-- FbEntity
    Projectile <|-- FbRocketEntity
    FbInventory <|-- FbFuelInventory
    FbEntity *-- FbFuelInventory : fuel chest
    FbEntity *-- FbInventory : rocket chest, misc chest
    FbEntity *-- FbFuelWarning
    FbEntity *-- FbItemHandler : for hoppers
    FbEntity ..> FbRocketEntity : launches
    FbPanelMenu --> FbEntity
    FbPanelMenu ..> FbPlayerChests : of its player
```

## Settings

[FbConfig](../../src/main/java/ts/mc/fb/FbConfig.java) declares the settings as static values ([CFG-2](../spec/08-settings-and-texts.md#settings)). Code reads them where it needs them, never caching them, so a change takes effect at once. The config is `SYNCED` because client code reads `TURN_SPEED` in `drive` and `GAUGE_FULL` in the panel.
