# TS Floating Base for bots

This folder lets bots of [mc-ts-bot](https://github.com/sjiagc/mc-ts-bot/blob/HEAD/README.md) use floating bases, with `bot.floatingBase`. How the base works for players is in the [user manual](../doc/user-manual/user-manual.md).

## Example

```ts
import type { Script } from 'mc-ts-bot'

const script: Script = (bot) => {
  bot.once('spawn', async () => {
    const fb = bot.floatingBase
    await fb.board()
    const panel = await fb.openPanel()
    await panel.deposit('ts:fb_fuel', 16)
    panel.close()
    await fb.flyTo({ x: 100, y: 90, z: -40 })
    await fb.land()
    await fb.getOff()
  })
}

export default script
```

Functions that wait for the server throw an error when it doesn't do what was asked, with the mod's own message if there is one. The bot doesn't walk to things: what it uses has to be in reach.

## Bases

| Function | Does | Needs |
|---|---|---|
| `nearest()` | The nearest base, or null | |
| `ridden`, `driving` | The base the bot is on, and whether it drives it | |
| `electricity(base)` | A base's electricity. Without `base`, the one the bot is on | |
| `place(block)` | Places a base on a block and returns it | `ts:fb` |
| `board(base)` | Gets on. Without `base`, the nearest | A free seat |
| `getOff()` | Gets off | The base on the ground or at the water's surface |
| `useTicket(mob)` | Loads a mob, or lets it off | `ts:fb_ticket` |
| `shrink(base)` | Turns a base into its item | `ts:fb_shrink_ray`, nobody on board |

## Flying and firing

Only the driver, the first on board, can fly. All of this needs electricity.

| Function | Does |
|---|---|
| `flyTo({ x, y, z }, { cruise, reach })` | Flies there, over what's in the way. `cruise` is the height to fly at, and `reach` how close is close enough (0.5) |
| `turnTo({ x, z })` | Turns towards a position on the spot |
| `land()` | Comes straight down to the ground, water or lava |
| `stop()` | Ends the flight. The function that was running throws an error |
| `fireAt(position)` | Fires a rocket. Needs `ts:fb_sight`, and a rocket in the rocket chest |

## Control panel

`openPanel()` returns the panel, which shows the fuel chest first:

| Function | Does |
|---|---|
| `select(chest)` | Shows `'fuel'`, `'rocket'`, `'misc'`, or the bot's own chest 1 to 9 |
| `items()`, `fuelCount` | What's in the chest shown, and how much fuel is in the fuel chest |
| `deposit(name, count)`, `withdraw(name, count)` | Moves items into or out of the chest shown |
| `close()` | Closes the panel |

## Files

| File | Content |
|---|---|
| `plugin.json` | What the mod adds to the game |
| `actions.ts`, `pilot.ts`, `panel.ts` | `bot.floatingBase`, the movement of a base, and the control panel |
| `examples/commands.ts` | A script to fly a bot by chat: `!board`, `!fly <x> <y> <z>`, `!land`, `!stop`, `!off` |
| `test/` | Tests of the actions |
| `package.json`, `tsconfig.json` | For Node.js and for editors |

When you change the mod, see [what has to be kept in step](../doc/spec/bot.md#kept-in-step-with-the-mod). Then run `npm run check-plugin -- ../mc-ts-floatingbase/bot` and `npm run test-plugin -- ../mc-ts-floatingbase/bot` in mc-ts-bot.
