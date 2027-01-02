# AGENTS.md

Guidance for AI coding agents (Claude Code, Codex, Copilot, etc.) working in this repository.

## Project overview

**TS Floating Base** (mod ID `ts_floatingbase`) is a NeoForge mod for Minecraft 26.3 with a flying, diving double-decker cat bus that carries players, mobs and chests, and fires rockets. It depends on the library mod [TS Common](https://github.com/sjiagc/mc-ts-common).

## Where to read first

| Document | For |
|---|---|
| [doc/detailed-design/design.md](doc/detailed-design/design.md) | How the code works, and which class implements which requirement |
| [doc/spec/spec.md](doc/spec/spec.md) | What the mod does, exactly. Numbered requirements such as `RKT-3` are binding |
| [doc/detailed-design/08-maintenance.md](doc/detailed-design/08-maintenance.md) | What has to be kept in sync, and how to test |
| [doc/user-manual/user-manual.md](doc/user-manual/user-manual.md) | For players |

## Repository layout

| Path | Purpose |
|---|---|
| `src/main/java/ts/mc/fb` | The code. `FbEntity` is the base itself, `client` is for the client only, `data` generates files |
| `src/generated/resources` | Made by `./gradlew runData` from the classes in `data`. Never edit these files by hand |
| `src/main/resources` | Textures and other files written by hand |
| `src/main/templates/META-INF/neoforge.mods.toml` | The mod's metadata, filled in from `gradle.properties` |
| `bot/` | The mod's plugin for bots of [mc-ts-bot](https://github.com/sjiagc/mc-ts-bot), in TypeScript. Not part of the jar |
| `tools/catbus/` | Python scripts that make the models and icons |
| `doc/` | The documents above |

## Commands

| Command | What it does |
|---|---|
| `./gradlew build` | Builds the jar into `build/libs` |
| `./gradlew runData` | Generates texts, models, recipes and advancements. Run it after changing anything in `data` |
| `./gradlew runClient`, `./gradlew runServer` | Starts a game or a dedicated server with the mod |

Requires Java 25, and TS Common in the shared Maven repository: run `./gradlew publish` in its project first. That repository is `../mvn-repo` by default. A checkout can use another one with `mvn_repo=<path>` in `local.properties`, which isn't in git.

There are no automated tests in Java. Check a change with temporary code, as [Testing](doc/detailed-design/08-maintenance.md#testing) describes, and delete that code afterwards. Use a copy of a world, never the user's own. Then go through the [acceptance tests](doc/spec/10-rebuild-and-tests.md#acceptance-tests) that it touches.

## Rules for this mod

- **The driver's client moves the base,** and the server checks what it asks for. Decide for each rule where it belongs. The server has the last word on anything that costs something or changes the world.
- A server can't load client classes. Keep those in `client`.
- Read a setting of `FbConfig` each time it's needed, and don't keep it: TS Common's commands can change it while the server runs.
- Texts are in `FbLanguageProvider` and in [chapter 8](doc/spec/08-settings-and-texts.md) of the specification, with their number.
- IDs and the keys of saved data are in players' worlds, so ask before changing one. Raise `PROTOCOL_VERSION` in `FbNetwork` when a network message changes.

## Bot plugin

- Node.js runs the TypeScript in `bot/` without a build. So use only syntax that can be left out: no `enum`s or constructor properties. From `mc-ts-bot`, import types only.
- `pilot.ts` repeats the movement of `FbEntity`. [Kept in step with the mod](doc/spec/bot.md#kept-in-step-with-the-mod) lists what else has to change along.
- It's specified in [doc/spec/bot.md](doc/spec/bot.md), which has a copy of `plugin.json`. Keep both the same.
- After such a change, run `npm run check-types`, `npm run check-plugin -- <this repository>/bot` and `npm run test-plugin -- <this repository>/bot` in `mc-ts-bot`.
- Bots never need a change in the Java code or Gradle files.

## Conventions for agents

- Read the existing code before adding to it, and follow its style. Keep changes small and focused, and show a design before a larger one.
- Update the specification, detailed design and user manual in the same commit as the code. Use the next free number for a new requirement, and never reuse an old one.
- Link to other repositories with GitHub links, never with relative paths.
- Never commit secrets or `local.properties`. Commit and push only when the user asks for it.
- If a requirement is unclear, ask. Don't guess.
