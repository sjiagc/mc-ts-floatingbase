# Floating Base: player guide

Floating Base adds a large vehicle for Minecraft 26.3 (NeoForge). It floats on water, dives under it, and flies on electricity made from fuel. It seats up to 4 players and 4 mobs, and has a fuel chest plus 10 on-board chests.

## Items

| Item | What it does |
|---|---|
| **Floating Base** | Places a floating base. Doesn't stack. |
| **Floating Base Fuel** | Burned by the base to make electricity. Stacks to 64. |
| **Shrink Ray** | The only tool that turns a placed base back into an item. |

All three items are in the **Floating Base** creative tab.

## Crafting

**Floating Base**

```
G D G      G = Block of Gold
D I D      D = Block of Diamond
G D G      I = Block of Iron
```

**Floating Base Fuel**

```
  R        R = Redstone Dust
C L C      L = Lapis Lazuli
C C C      C = Coal
```

**Shrink Ray**

```
  N        N = Lantern
L R L      L = Lapis Lazuli
  F        R = Redstone Dust
           F = Floating Base Fuel
```

You can always craft these items. Their recipes appear in the recipe book as you earn the mod's advancements:

| Advancement | How to earn it | Recipe unlocked |
|---|---|---|
| Floating base | Have a Block of Diamond and a Block of Lapis Lazuli in your inventory | Floating Base |
| Fuel for floating base | Have a Floating Base item | Floating Base Fuel |
| Light to shrink floating base | Have Floating Base Fuel | Shrink Ray |

## Placing a base

Hold a Floating Base and right-click a block or a water surface. The base appears where you clicked and faces the way you're looking. It is 6 blocks wide and 4 blocks tall. If there isn't enough room, nothing happens. Placing a base uses up the item, unless you're in Creative mode.

If you renamed the item on an anvil, the base keeps that name.

## Getting on and off

- **Board:** right-click the base.
- **Get off:** press Sneak (Shift). You can only get off while the base is on the ground or floating at the water's surface. In the air or under water, Sneak does nothing. A waterlogged block, such as a waterlogged slab, counts as water.

A base carries up to **4 players** and **4 other mobs**; server owners can lower these limits (see [Settings](#settings)). Mobs that walk into a base climb aboard by themselves, unless they're water mobs, wider than the base, or mobs that also refuse to ride boats, such as the Creaking. The first player to board is the driver.

While the base is in water, its passengers don't run out of air.

## Controls

| Key | Action |
|---|---|
| W / S | Move forward / backward |
| A / D | Turn left / right |
| Space | Rise |
| C | Sink |
| Ctrl + P | Open the control panel |
| Ctrl + I | Toggle immersive view |
| Sneak (Shift) | Get off (only on the ground or the water's surface) |

Only the driver can steer, rise and sink. To change these keys, open **Options > Controls > Key Binds** and find the **Floating Base** section.

**Immersive view** hides the base's model from you while you're on board, so it doesn't block your view. It turns off when you get off.

## Fuel and electricity

The base runs on electricity:

- When its electricity falls below 100, it burns up to 4 Floating Base Fuel at a time from the fuel chest. Each fuel gives 500 electricity. These are the default numbers; see [Settings](#settings).
- Moving and turning use electricity. The more passengers on board, the more it uses.
- With no electricity left, you can't drive or turn. In water you can still rise but not sink; on land you can still sink but not rise.

To fuel a base, **sneak and right-click** it to open the fuel chest, then put Floating Base Fuel in. You can store any item in the fuel chest, but only Floating Base Fuel gets burned.

There's no electricity gauge yet. If the base stops responding, add more fuel.

With no driver, the base floats up to the water's surface, or settles onto the ground.

## Storage

Each base has 11 large chests, each with 54 slots:

- **Fuel chest:** sneak and right-click the base, or use the control panel.
- **Chests 1 to 3:** open the control panel (Ctrl + P while on board) and click a button.

The base also holds chests 4 to 10. The control panel can't open them yet, so for now you can only use chests 1 to 3.

A chest closes if you move more than 12 blocks away from the base, or if the base is removed.

The control panel closes when you get off the base.

## Picking a base back up

Stand off the base, hold a **Shrink Ray** in your main hand, and hit the base. It turns back into a Floating Base item. That item keeps the base's electricity and the contents of all its chests. Place it again and everything is still there.

Hitting a base with anything else, or while you're on board, does nothing. This is also true in Creative mode. If the `entity_drops` game rule is off, the base disappears without dropping its item, and its contents are lost.

## Other things to know

- Fire and lava don't hurt a base, and it never takes fall damage.
- Players and mobs can't push a base around.

## Settings

The settings are in `config/floatingbase-synced.toml`. To use different settings in one world, put a copy in that world's `syncedconfig` folder. On a server, players get the server's settings when they join. In single-player you can also change them in game: open **Mods**, select **Floating Base** and click **Config**.

| Setting | Default | What it does |
|---|---|---|
| `fuelElectricity` | 500 | Electricity from one Floating Base Fuel |
| `fuelBurnBatch` | 4 | Most fuel burned at once when recharging |
| `rechargeBelow` | 100 | The base burns fuel when its electricity falls below this |
| `turnSpeed` | 3.0 | Turning speed, in degrees per tick |
| `maxPlayerPassengers` | 4 | Most players on one base (1 to 4) |
| `maxOtherPassengers` | 4 | Most other mobs on one base (0 to 4) |
