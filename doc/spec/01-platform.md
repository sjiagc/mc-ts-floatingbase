# 1. Platform

[Contents](README.md) · Next: [Items and progression](02-items.md)

## Versions

| | |
|---|---|
| Minecraft | 26.3, exactly (`[26.3]`) |
| NeoForge | 26.3.0.100 or later |
| Java | 25 |
| Gradle | 9.2.1, through the wrapper |
| Build plugin | `net.neoforged.moddev` 2.0.150 (ModDevGradle) |
| Toolchain resolver | `org.gradle.toolchains.foojay-resolver-convention` 1.0.0 |
| ts-common | 1.0.0-26.3 or later |
| Names in code | Mojang's official mappings |
| Art scripts | Python 3, standard library only |

## Project

**PLT-1.** The project has these identities:

| | |
|---|---|
| Mod ID | `ts_floatingbase` |
| Mod name | TS Floating Base |
| Version | `1.0.0-26.3` |
| Gradle project and jar name | `ts-mc-floatingbase` |
| Maven coordinates | `ts.mc.fb:ts-mc-floatingbase:1.0.0-26.3` |
| Root Java package | `ts.mc.fb` |
| Licence | All Rights Reserved |
| Author | Tom Shen |

**PLT-2.** The mod metadata (`neoforge.mods.toml`) is a template in `src/main/templates/META-INF`, filled in from `gradle.properties` at build time. It declares:

- the description: "A large floating vehicle that sails on water, dives under it and flies on electricity made from fuel. Carries up to 5 players and 4 mobs, with a fuel chest, a rocket chest, and 9 chests of each player's own.";
- the icon `ts_floatingbase.png` with `iconBlur=false`;
- three required dependencies on both sides: `neoforge` (`[26.3.0.100,)`), `minecraft` (`[26.3]`) and `ts_common` (`[1.0.0-26.3,)`, loaded before this mod: `ordering="AFTER"`).

**PLT-3.** The build takes ts-common from a Maven repository in a folder next to the project, `../mvn-repo` (property `mvn_repo`), and publishes this mod to the same folder. An optional `local.properties`, not in git, overrides any Gradle property.

**PLT-4.** `src/generated/resources` is a resource folder of the main source set, and its contents are committed. Java compiles as UTF-8.

**PLT-5.** The build has these run configurations:

| Task | What it runs |
|---|---|
| `runClient` | The game, in `run/` |
| `runServer` | A dedicated server without a window, in `run-server/` |
| `runMpClient1`, `runMpClient2` | Two clients named `Dev` and `Dev2` that join `localhost`; the second uses `run-client2/` |
| `runGameTestServer` | A headless server for game tests |
| `runData` | Client data generation: `--all`, output to `src/generated/resources`, existing files from `src/main/resources` |

**PLT-6.** A GitHub workflow builds the project with JDK 25 (Temurin) on every push and pull request. It can only pass if ts-common is available to it, which the workflow doesn't arrange.

## Namespaces and IDs

**PLT-7.** The mod registers things in two namespaces. These IDs are saved in worlds, so they must not change.

| Kind | ID |
|---|---|
| Items | `ts:fb`, `ts:fb_fuel`, `ts:fb_shrink_ray`, `ts:fb_ticket`, `ts:fb_rocket`, `ts:fb_sight` |
| Entity types | `ts:fb` (the base), `ts:fb_rocket` |
| Particle types | `ts:fb_rocket_explosion`, `ts:fb_rocket_explosion_emitter` |
| Recipes and advancements | One of each per item, with the item's ID |
| GUI sprite | `ts:hud/aim_crosshair` |
| Textures and item models | Under `assets/ts` |
| Menu type | `ts_floatingbase:panel` |
| Creative tab | `ts_floatingbase:fb` |
| Data component | `ts_floatingbase:stored_base` |
| Player attachment | `ts_floatingbase:player_chests` |
| Attribute modifier | `ts_floatingbase:fit_in_base` |
| Network messages | `ts_floatingbase:open_panel`, `ts_floatingbase:get_off`, `ts_floatingbase:fire_rocket` |
| Key category | `ts_floatingbase:fb` |
| Model layers | `ts_floatingbase:floatingbase#main`, `ts_floatingbase:rocket#main` |
| Translations | `assets/ts_floatingbase/lang/en_us.json` |

**PLT-8.** The entity types are registered as follows. Both are in the `MISC` category.

| | Base | Rocket |
|---|---|---|
| Hitbox (width × height) | 5.0 × 4.625 | 0.45 × 0.45 |
| Fire immune | Yes | Yes |
| Client tracking range (chunks) | 5 | 10 |
| Update interval (ticks) | 3 | 10 |
| Loot table | Default | None |

**PLT-9.** Both particle types are simple particles without data that override the player's particle limit, like vanilla's explosions.

## The ts-common library

ts-common is a separate project (`../mc-ts-common`) with its own README. This mod uses these parts of it:

| Part | What it is |
|---|---|
| `ts.mc.common.data.TsRecipeOutput` | Wraps a recipe output, turning shaped recipes into the type `ts:crafting_shaped` |
| `ts:crafting_shaped` | A shaped recipe that behaves like vanilla's but shows in the recipe book's TS tab |
| `ts.mc.common.advancement.TsAdvancements.root()` | A stand-in for the advancement `ts:root`, to use as a parent |
| `assets/ts/textures/item/ts.png` | The TS icon, a badge on this mod's icon ([pixels](09-art.md#mod-icon)) |

**PLT-10.** If ts-common has to be rebuilt too, it must supply the following:

- **Registrations in `ts`:** the recipe book category `ts:ts`; an item `ts:ts` named "TS" that is only the tab's icon and is in no creative tab; and the recipe serializer `ts:crafting_shaped`.
- **The recipe type:** a subclass of vanilla's `ShapedRecipe` that reuses its codecs and returns the TS category. It has to be a subclass, because the recipe book only lays ingredients out in their shape for that class. It needs an access transformer that makes `ShapedRecipe.result` public.
- **The recipe book tab:** added after vanilla's crafting tabs the first time the player joins a world. `CraftingRecipeBookComponent.TABS` is a constant, so an access transformer makes it public and not final. It can't be done at client setup, because item stacks can't be made yet. The crafting search tab lists vanilla's four categories plus this one.
- **The advancement `ts:root`:** title "TS", description "Advancements from TS mods", icon `ts:ts`, background `ts:background/advancement` (64 × 64). It is earned on a player's first tick, with no toast and no chat message.

## Data generation

**PLT-11.** Recipes, advancements, item models and translations are generated by `runData`, never written by hand. Item models are flat (`minecraft:item/generated`) with the texture `ts:item/<item>`.

**PLT-12.** The remaining resources are files in `src/main/resources`: the textures, the mod icon, and `assets/ts/particles/fb_rocket_explosion.json`, which lists vanilla's 16 explosion textures, `minecraft:explosion_0` to `minecraft:explosion_15`, in order. The emitter needs no such file.

## Pitfalls of this platform

These cost time in the first build:

- **Recipes and advancements are registry entries** in 26.3. Generate them in `GatherDataRegistryEntriesEvent` with `gatherFor("ts_floatingbase", "ts")`. Without the second namespace, everything in `ts` is silently left out.
- **The model generator checks that every item in its namespace has a model.** ts-common registers an item in `ts` as well, so limit the known items to this mod's own.
- **The left mouse button is 1, not 0,** because 26.3 uses SDL input. Use `InputConstants.MOUSE_BUTTON_LEFT`.
- **Entities have no movement smoothing by default.** See [VEH-13](03-base.md#movement).
- **The mod's client code** must be in classes that a dedicated server never loads.
