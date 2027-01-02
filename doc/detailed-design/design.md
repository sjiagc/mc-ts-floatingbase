# TS Floating Base: detailed design

This describes how the code implements the [specification](../spec/spec.md): which class does what, how they work together, and why it's done that way. This page gives the big picture; the chapters go into detail. The [user manual](../user-manual/user-manual.md) explains how to play.

Rules and numbers aren't repeated here. References such as [VEH-9](../spec/03-base.md#movement) lead to the specification, and constants are given by name. If the code and the specification disagree, one of them has a mistake.

## What the mod is

TS Floating Base adds one vehicle, a double-decker cat bus, and six items around it. It is a port of an older mod for Forge 1.16.3 to NeoForge for Minecraft 26.3, with the model redesigned as a cat bus.

It depends on **ts-common**, a separate library mod (`../mc-ts-common`) that supplies the TS tabs in the recipe book and the Advancements screen. See [Platform](../spec/01-platform.md) for versions, IDs and the exact parts used.

## Structure

```mermaid
flowchart TB
    subgraph client [Client only]
        input[Keys, Sneak, aiming]
        screen[Panel screen]
        render[Renderers, models, particles]
    end
    subgraph common [Client and server]
        base[FbEntity: the base]
        rocket[FbRocketEntity: the rocket]
        menu[FbPanelMenu]
        items[Items and ticket]
        events[FbCommonEvents: passenger safety]
        config[FbConfig]
    end
    subgraph build [Build time]
        data[Data generators]
        art[Python art scripts]
    end
    input -- driver input --> base
    input -- payloads --> net[FbNetwork] --> base
    screen <--> menu --> base
    items --> base
    events --> base
    base -- launches --> rocket
    render --> base
    render --> rocket
    config --> base
    art -- models, textures --> render
    data -- recipes, models, texts --> items
```

The base entity is the centre: it owns movement, electricity, passengers and its three chests. Everything else feeds it input, shows it, or reacts to its passengers.

## Main decisions

| Decision | Reason | Details |
|---|---|---|
| The base extends plain `Entity`, not a vanilla vehicle | Its movement and two kinds of seats fit none of them | [The base](02-base.md) |
| The driver's client simulates movement, as with vanilla's boats | Driving responds at once, and vanilla already sends and checks the positions | [Movement](02-base.md#movement) |
| Electricity is charged from how far the base moved, on the server | It works the same whether a client or the server moved the base | [Electricity](02-base.md#electricity) |
| Players and mobs have separate seat lists | Each kind has its own deck, limit and facing | [Seats](03-passengers.md#seats) |
| Big mobs are shrunk with vanilla's `scale` attribute | Vanilla then handles the model, the hitbox and the syncing | [Shrinking mobs](03-passengers.md#shrinking-mobs) |
| Server and clients steer the rocket with the same code from a synced firing line | It flies smoothly without extra updates | [Rockets](04-rockets.md) |
| One menu grid shows whichever chest is selected | Switching needs no packet and no new screen | [Panel](05-panel-and-storage.md#the-menu) |
| Vanilla mechanisms are used before custom messages | Only three empty messages are needed | [Messages](05-panel-and-storage.md#network-messages) |
| Models and most textures come from scripts | The model, texture and wireframe can't drift apart | [Art](07-data-and-art.md#art-scripts) |
| Recipes, advancements, item models and texts are generated | Names and IDs come from the code | [Data generation](07-data-and-art.md#data-generation) |

## Chapters

| Chapter | Covers |
|---|---|
| [1. Code structure](01-structure.md) | Packages, entry points, registration, client and server |
| [2. The base](02-base.md) | `FbEntity`: tick, movement, electricity, warnings, damage, saving |
| [3. Passengers](03-passengers.md) | Seats, shrinking mobs, safety, tickets, getting off |
| [4. Rockets](04-rockets.md) | Firing, flight, hits, explosion, trail |
| [5. Panel and storage](05-panel-and-storage.md) | Chests, menu, screen, hoppers, network messages |
| [6. Client](06-client.md) | Keys, Sneak, auto-landing, aiming, HUD, rendering |
| [7. Data and art](07-data-and-art.md) | Data generators, art scripts |
| [8. Maintenance](08-maintenance.md) | Keeping things in sync, testing |

## Where to start when changing something

- **A rule or a number:** change it in the specification first, then find its class in the [requirement map](#where-each-requirement-is-implemented).
- **The model, seats or sizes:** see [Keeping things in sync](08-maintenance.md#keeping-things-in-sync).
- **How to test it:** see [Testing](08-maintenance.md#testing).

Accepted shortcomings are listed under [Known limitations](../spec/10-rebuild-and-tests.md#known-limitations).

## Where each requirement is implemented

Classes are under `src/main/java/ts/mc/fb`.

| Requirements | Class |
|---|---|
| PLT-1 to PLT-6 | `build.gradle`, `gradle.properties`, `src/main/templates` |
| PLT-7 to PLT-9 | [FbItems](../../src/main/java/ts/mc/fb/setup/FbItems.java), [FbEntities](../../src/main/java/ts/mc/fb/setup/FbEntities.java), [FbParticles](../../src/main/java/ts/mc/fb/setup/FbParticles.java) and the other classes in `setup` |
| PLT-11 | The classes in `data` |
| PLT-10 | The separate project ts-common |
| PLT-12 | The files in `src/main/resources` |
| ITM-1 | [FbItems](../../src/main/java/ts/mc/fb/setup/FbItems.java) |
| ITM-2 | [FbCreativeTabs](../../src/main/java/ts/mc/fb/setup/FbCreativeTabs.java) |
| ITM-3 to ITM-5 | [FbItem](../../src/main/java/ts/mc/fb/item/FbItem.java) |
| ITM-6 to ITM-8 | [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java): `hurtServer` |
| ITM-9 to ITM-13 | [FbTicketItem](../../src/main/java/ts/mc/fb/item/FbTicketItem.java) |
| ITM-14 to ITM-17 | [FbRecipeProvider](../../src/main/java/ts/mc/fb/data/FbRecipeProvider.java), [FbAdvancements](../../src/main/java/ts/mc/fb/data/FbAdvancements.java) |
| VEH-1 to VEH-18, VEH-22 to VEH-26 | [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java) |
| VEH-19 to VEH-21 | [FbFuelWarning](../../src/main/java/ts/mc/fb/entity/FbFuelWarning.java) |
| PAS-1 to PAS-15, PAS-17, PAS-19, PAS-21, PAS-23 | [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java) |
| PAS-11, PAS-16, PAS-18, PAS-22, PAS-24 | [FbCommonEvents](../../src/main/java/ts/mc/fb/FbCommonEvents.java); chasing mobs also in [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java) |
| PAS-20 | [FbClientEvents](../../src/main/java/ts/mc/fb/client/FbClientEvents.java) |
| RKT-1 to RKT-7 | [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java): `fireRocket` |
| RKT-8 to RKT-23 | [FbRocketEntity](../../src/main/java/ts/mc/fb/entity/FbRocketEntity.java), [FbRocketRenderer](../../src/main/java/ts/mc/fb/client/render/FbRocketRenderer.java) |
| RKT-24 | [FbRocketExplosionParticles](../../src/main/java/ts/mc/fb/client/render/FbRocketExplosionParticles.java), [FbRocketEntity](../../src/main/java/ts/mc/fb/entity/FbRocketEntity.java) |
| PNL-1 to PNL-3, PNL-18 | [FbInventory](../../src/main/java/ts/mc/fb/entity/FbInventory.java), [FbFuelInventory](../../src/main/java/ts/mc/fb/entity/FbFuelInventory.java), [FbPlayerChests](../../src/main/java/ts/mc/fb/entity/FbPlayerChests.java) |
| PNL-4 to PNL-9 | [FbPanelMenu](../../src/main/java/ts/mc/fb/menu/FbPanelMenu.java) |
| PNL-10 to PNL-13 | [FbPanelScreen](../../src/main/java/ts/mc/fb/client/gui/FbPanelScreen.java) |
| PNL-14 to PNL-16 | [FbItemHandler](../../src/main/java/ts/mc/fb/entity/FbItemHandler.java) |
| PNL-17 | [FbNetwork](../../src/main/java/ts/mc/fb/network/FbNetwork.java) |
| CLI-1 to CLI-5, CLI-12 | [FbKeyBindings](../../src/main/java/ts/mc/fb/client/FbKeyBindings.java) |
| CLI-6 to CLI-8, CLI-19 | [FbClientEvents](../../src/main/java/ts/mc/fb/client/FbClientEvents.java) |
| CLI-9 to CLI-11 | [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java): `drive`, `updateAutoLanding` |
| CLI-13 to CLI-16 | [FbAiming](../../src/main/java/ts/mc/fb/client/FbAiming.java) |
| CLI-17, CLI-18, CLI-20 | [FbClientState](../../src/main/java/ts/mc/fb/client/FbClientState.java), [FbRenderer](../../src/main/java/ts/mc/fb/client/render/FbRenderer.java) |
| CLI-21 | [FbRocketRenderer](../../src/main/java/ts/mc/fb/client/render/FbRocketRenderer.java) |
| CFG-1 to CFG-3 | [FbConfig](../../src/main/java/ts/mc/fb/FbConfig.java) |
| CFG-4 | [FbLanguageProvider](../../src/main/java/ts/mc/fb/data/FbLanguageProvider.java) |
