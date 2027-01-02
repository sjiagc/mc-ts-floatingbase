# TS Floating Base: user manual

TS Floating Base adds a large vehicle for Minecraft 26.3 (NeoForge): a double-decker cat bus. It floats on water, dives under it, and flies on electricity made from fuel. It seats up to 5 players on the upper deck and 4 mobs on the lower deck, and has a fuel chest, a rocket chest and a misc chest, plus 9 chests of your own that you can open from any base. It fires rockets shaped like a cat's paw.

![The floating base from the side and from the front](images/outside.svg)

## Items

| | Item | What it does |
|---|---|---|
| ![Floating Base](images/fb.png) | **Floating Base** | Places a floating base. Doesn't stack. |
| ![FB Fuel](images/fb_fuel.png) | **FB Fuel** | Burned by the base to make electricity. Stacks to 64. |
| ![FB Shrink Ray](images/fb_shrink_ray.png) | **FB Shrink Ray** | The only tool that turns a placed base back into an item. Doesn't stack. |
| ![FB Ticket](images/fb_ticket.png) | **FB Ticket** | Loads a mob onto a floating base, or lets it off. Each load or unload uses up one ticket. Stacks to 64. |
| ![FB Rocket](images/fb_rocket.png) | **FB Rocket** | A rocket shaped like a cat's paw. Load it into a base's rocket chest and fire it (see [Firing rockets](#firing-rockets)). Stacks to 64. |
| ![FB Sight](images/fb_sight.png) | **FB Sight** | Hold it in your main hand on a base to aim, zoom and fire rockets. Doesn't stack. |

All of these items are in the **Floating Base** creative tab.

## Crafting

**Floating Base**

```
G D G      G = Block of Gold
D I D      D = Block of Diamond
G D G      I = Block of Iron
```

**FB Fuel**

```
  R        R = Redstone Dust
C L C      L = Lapis Lazuli
C C C      C = Coal
```

**FB Shrink Ray**

```
  N        N = Copper Lantern
L R L      L = Lapis Lazuli
  F        R = Redstone Dust
           F = FB Fuel
```

**FB Ticket**

```
P E P      P = Paper
P D P      E = Emerald
P E P      D = Diamond
```

**FB Rocket**

```
T      T = TNT
F      F = Firework Rocket (any)
```

**FB Sight**

```
C   C      C = Block of Copper
G D G      G = Block of Gold
I R I      D = Block of Diamond
           I = Block of Iron
           R = Block of Redstone
```

![The TS icon](images/ts.png)

You can always craft these items. In the recipe book they have a tab of their own, **TS**, with this icon, under vanilla's tabs; the search tab shows them too. The TS tab comes from the **ts-common** mod, which TS Floating Base needs installed next to it. Their recipes appear in the recipe book as you earn the mod's advancements. In the Advancements screen (L) these are in the **TS** tab, also from ts-common, as a branch: TS → Floating base → Fuel for floating base → Light to shrink floating base, with Sight for floating base → Rockets for floating base as a second branch after Fuel, and Tickets for floating base as a second branch after Floating base.

| Advancement | How to earn it | Recipe unlocked |
|---|---|---|
| Floating base | Have a Block of Diamond, a Block of Iron and a Block of Gold in your inventory | Floating Base |
| Fuel for floating base | Have a Floating Base item | FB Fuel |
| Light to shrink floating base | Have FB Fuel | FB Shrink Ray |
| Sight for floating base | Have FB Fuel | FB Sight |
| Rockets for floating base | Have an FB Sight | FB Rocket |
| Tickets for floating base | Have a Floating Base item | FB Ticket |

## Placing a base

Hold a Floating Base and right-click a block or a water surface. The base appears where you clicked and faces the way you're looking. It is 5 blocks long, 5 blocks wide and about 4½ blocks tall. If there isn't enough room, nothing happens. Placing a base uses up the item, unless you're in Creative mode.

If you renamed the item on an anvil, the base keeps that name.

## Getting on and off

- **Board:** right-click the base.
- **Get off:** tap Sneak (Shift). As the driver, don't hold it, and wait 2 seconds after landing (see [Controls](#controls)). You can only get off while the base is on the ground or floating at the water's surface. In the air, under water (even resting on the bottom of a lake or the sea) or in lava, Sneak doesn't get you off; for the driver it sinks the base instead (see [Controls](#controls)). Shallow water is fine. A waterlogged block, such as a waterlogged slab, counts as water.

When you get off, you're put just outside the base, on the first safe spot it finds: ground level first, starting at your right side, then your left, the corners, behind and ahead. Spots with lava, fire or a drop, or without room to stand, are skipped. On open water you're put in the water beside the base. If there's no room anywhere, you stay where you are.

A base carries up to **5 players** and **4 other mobs**; server owners can lower these limits (see [Settings](#settings)).

- **Players** sit on the upper deck. The first player to board is the driver and sits in front, behind the open windscreen above the cat's face; the others sit behind in a 2 by 2 square, facing the side windows. When you sit down in one of those seats, your view turns to the window, and it turns along with the base. You can still look around, up to 105° either way.
- **Mobs** stand on four carpets on the lower deck, a whole deck below the players: two side by side at the front facing forwards, two at the back facing backwards. Big mobs, including horses, are shrunk to fit.

![Both decks from above, with the seats of 4 mobs and 5 players](images/decks.svg)

In this drawing, the front of the base is at the top, and **P** is a player.

**Loading mobs with an FB Ticket.** Mobs only board with a ticket; bumping into a base doesn't load them.

- **Load:** hold an FB Ticket and right-click a mob. It boards the nearest floating base within 16 blocks that has a free mob seat. This uses up one ticket (not in Creative mode); if the mob can't board, you keep the ticket.
- **Unload:** point at a mob on the lower deck, through the base's windows, and right-click it with a ticket. It gets off at a safe spot beside the base, the same way players do. This also uses up one ticket (not in Creative mode). Right-clicking the base with a ticket while not pointing at a mob does nothing (you don't board it).
- Tickets work on any mob that fits, including villagers (they don't open their trading screen).
- **Big mobs shrink to fit.** A mob taller than 1.9 blocks or wider than 1.1 blocks, such as a horse, camel, iron golem, ravager or ghast, gets smaller when it boards and goes back to its own size when it gets off. A Warden that stays calm for about a minute gets off by itself and burrows away, as it always does.
- Mobs that can't ride: water mobs, the Ender Dragon and the Wither, mobs carrying a rider, and mobs that also refuse to ride boats, such as the Creaking. Nobody can climb onto a mob while it's on the base. A message above your hotbar tells you when a mob can't board or no base is in range.

The base is 5 blocks long, 5 wide and about 4½ tall, with six paws along each side, from its nose to the tip of its short tail; only the tail and the last pair of paws stick out a little at the back.

Passengers, players and mobs alike, are safe while they ride:

- **Nothing can hurt them:** no attacks, arrows, explosions, fire, lava, falls or hunger. Only falling into the void and `/kill` still work.
- **Mobs can't see them:** monsters and other mobs don't target passengers, and a mob already chasing someone gives up once they board.
- **They don't run out of air** while the base is under water, so the air bubbles are hidden on board.
- **They can't get harmful effects,** such as Darkness from a Warden, Mining Fatigue from an Elder Guardian, or Poison. Effects they already had when they boarded stay until they run out. An Elder Guardian's ghost can still appear on your screen, but does nothing. Weakness is blocked too, so let a zombie villager off before you cure it.
- **Players see clearly under water:** there's no underwater haze on board, so you can see as far as your render distance.
- **Players see in the dark:** players get Night Vision as soon as they board, renewed every 10 seconds, without particles or an icon. It goes away when you get off; a Night Vision potion you drank yourself is kept.

So you can drive through lava too (the base doesn't float on lava; it sinks unless you drive).

## Controls

| Key | Action |
|---|---|
| W / S | Move forward / backward |
| A / D | Turn left / right |
| Space | Rise |
| Ctrl + L | Auto-land: start or stop |
| Ctrl + P | Open the control panel |
| Ctrl + I | Toggle immersive view |
| Ctrl + left click | With an FB Sight in your main hand: fire one rocket where you're looking (see [Firing rockets](#firing-rockets)) |
| Ctrl, held | With an FB Sight in your main hand: aim, which shows the aiming crosshair (first person only) |
| Ctrl + right mouse button, held | Zoom in 4 times while aiming |
| Sneak (Shift), held | Sink; at the water's surface, hold for half a second to dive |
| Sneak (Shift), a quick tap | Get off, on the ground or at the water's surface |

The base drives, turns, rises and sinks more slowly in water, including at the surface (two thirds of its normal speed), and in lava (half).

Only the driver can steer, rise, sink and auto-land. Any player on board can open the control panel, and fire rockets if they hold an FB Sight.

**Hold Sneak to sink, tap it to get off.** For the driver:

- **Holding** it sinks the base: at once in the air, under water or in lava, and after half a second at the water's surface. On the ground, holding it does nothing.
- **A quick tap** (less than half a second) gets you off, on the ground or at the water's surface.
- **For 2 seconds after sinking or landing,** a tap doesn't get you off yet. So you can come down with short presses without being thrown off when the base lands. A message tells you to wait.

If you're holding Sneak when the base lands, you stay on board. For passengers, Sneak never sinks the base: one press gets them off where that's possible.

**Auto-land** (Ctrl + L) lowers the base at normal sinking speed, slowing down for the last 1½ blocks for a soft landing, until it touches something that isn't air: the ground or a block, water (it then floats at the surface) or lava (it then hovers on top). Pressing Ctrl + L again, Rise, sinking with Sneak, or any driving or turning key (W, A, S, D) stops it. A driving key you were already holding when you pressed Ctrl + L doesn't stop it, so you can keep driving forwards while it lands; once you let go of that key, pressing it again does. A message above your hotbar says when it starts and when it lands or stops. Ctrl + L doesn't open the Advancements screen, which is on plain L.

To change these keys, open **Options > Controls > Key Binds** and find the **Floating Base** section.

**Immersive view** shows you the base as a green wireframe while you're on board, so it doesn't block your view. Other players still see the whole base. It turns off when you get off.

## Fuel and electricity

The base runs on electricity:

- When its electricity falls below 100, it burns up to 4 FB Fuel at a time from the fuel chest. Each fuel gives 500 electricity. These are the default numbers; see [Settings](#settings).
- Moving and turning use electricity. The more passengers on board, the more it uses. The same distance or turn uses 1.5 times as much in water, including at the surface, and twice as much in lava. Being teleported, for example with `/tp`, is free.
- With no electricity left, you can't drive or turn. In water you can still rise but not sink; on land you can still sink but not rise.

To fuel a base, open its control panel: press **Ctrl + P** while on board, or **sneak and right-click** the base from outside. The panel opens on the fuel chest; put FB Fuel in. The fuel chest takes nothing else.

**Fuel warnings** appear above the hotbar when the fuel chest has 10 FB Fuel or fewer. Yellow shows how much fuel is left. Red means the chest is empty and electricity is at 500 or less, and shows how much electricity is left. You see one:

- when you get on as the driver, after about 3 seconds;
- when you become the driver because the driver got off;
- each time the base burns fuel;
- when the red warning first applies: with an empty chest, as electricity falls to 500;
- every 10 seconds while the base is moving, turning or otherwise using electricity. It doesn't repeat while you're parked.

Everyone on board sees the last three. Driving alone in the air, 500 electricity takes you about 500 blocks, or 24 seconds at full speed.

The control panel shows how much power is left:

- **Electricity gauge:** fills from the bottom and turns from green to yellow to red as power drops. The number under it is the exact amount; hover over the gauge to see it out of the gauge's full mark (2,000 by default).
- **Fuel:** the total FB Fuel in the fuel chest.

With no driver, the base floats up to the water's surface, or settles onto the ground.

## Firing rockets

Any player on board with an **FB Sight** in their main hand can **Ctrl + left click** to fire one FB Rocket from the **rocket chest**. It leaves the cat's mouth straight ahead, quite slowly (9 blocks a second), and turns to the way you were looking when you clicked, by 180° a second. Then it speeds up to 90 blocks a second within half a second while moving over to your line of sight, and flies straight along it without falling. So it hits what was under your crosshair when you clicked, unless that's so close that the rocket hasn't reached your line of sight yet.

- **It explodes on the first thing it hits,** a block or a mob, or in mid-air 3 seconds after it's fired. The explosion is as strong as TNT's and breaks blocks. If the rocket flies out of the area the game is simulating around players, it disappears without exploding.
- **Aiming:** hold **Ctrl** and the crosshair changes to a ring with a dot in the middle. Hold the **right mouse button** as well to zoom in 4 times; the view then also turns 4 times more slowly, for finer aim. Both work only in first person.
- **It curves:** the further you aim away from straight ahead, the wider the curve, and the further away a target has to be to get hit exactly. The driver can only look 105° to either side, so only passengers can fire backwards.
- **The base is safe:** your rocket passes through your own base and everyone on it, and its explosion can't hurt or push them.
- **Keep your distance:** the base only fires when there are no solid blocks within **8 blocks** of it on the side you aim at: in front, behind, left, right, above or below, whichever is closest to where you look. Blocks on the other sides don't matter. So on the ground you can fire level or up, but not steeply down, and you can fire along a wall but not at it. Water, lava and plants like grass don't count, but leaves do. Too close, a message says how far the nearest block is. The distance can be changed or turned off with `rocketClearance` in the [settings](#settings).
- **Mind the front:** rockets always leave through the cat's mouth. If you aim to the side or backwards with a wall close in front of the bus, the rocket can hit that wall before it has turned.
- **Load it first:** open the control panel, click **Rocket** (under **Fuel**) and put FB Rockets in. When there are none left, a message says so.
- **It costs electricity:** each rocket uses 20 electricity, however many are on board. Without enough, a message says how much is needed.
- **Half a second between rockets:** a base fires at most one rocket every half second, however fast you or other passengers click. Extra clicks are ignored.
- In Controls these keys are **Fire Rocket** and **Zoom In While Aiming**. On a base with the sight in your main hand and Ctrl held, a left click only fires rockets and a right click only zooms: they don't also hit, break or use anything. Without the sight or off the base, you can't aim, zoom or fire, and Ctrl + click works as usual.
- Rockets you fire count as yours. If the `tnt_explodes` game rule is off, they don't explode.

## Storage

The control panel (Ctrl + P on board, or sneak and right-click from outside) shows 13 chests with 54 slots each:

- **Fuel chest and rocket chest:** these belong to the base. Everyone who opens this base's panel shares them. Click **Fuel** under the fuel count, or **Rocket** under that. The panel opens on the fuel chest. The fuel chest only takes FB Fuel and the rocket chest only takes FB Rockets. Anything else already in them from an older version stays there until you take it out.
- **Misc chest:** this also belongs to the base and is shared, for anything else you want to keep on board. Click **Misc** under **Rocket**. It doesn't take Floating Bases, shulker boxes or bundles.
- **Chests 1 to 9:** these belong to you, like an ender chest. Click the numbered tabs above the chest grid to switch between them. Each player sees only their own, and you see the same items from the panel of any base. They stay with you when you die, and they aren't affected when a base is shrunk or lost.

The panel works like a large chest, including shift-clicking items between the chest and your inventory. It closes if you move more than 12 blocks away from the base, or if the base is removed.

**Hoppers and pipes.** Hoppers, droppers and item pipes from other mods can reach the base's fuel, rocket and misc chests, but not anyone's chests 1 to 9:

- **Putting items in:** FB Fuel goes into the fuel chest and FB Rockets into the rocket chest. If that chest is full, they wait in the hopper. Everything else goes into the misc chest, except what it doesn't take.
- **Taking items out:** items come out of the rocket chest first, then the fuel chest, then the misc chest. So a hopper below a base empties all three.

## Picking a base back up

Stand off the base, hold a **FB Shrink Ray** in your main hand, and hit the base. It turns back into a Floating Base item. The base has to be empty: with any player or mob on board, nothing happens and a message says why. Let mobs off with FB Tickets first. That item keeps the base's electricity and the contents of its fuel, rocket and misc chests; hover over it to see them. Place it again and everything is still there. Your chests 1 to 9 are yours, not the base's, so shrinking a base doesn't touch them.

Hitting a base with anything else, or while you're on board, does nothing. This is also true in Creative mode. If the `entity_drops` game rule is off, the base disappears without dropping its item, and its contents are lost.

## Other things to know

- Fire and lava don't hurt a base, and it never takes fall damage.
- Players and mobs can't push a base around.

## Settings

The settings are in `config/ts_floatingbase-synced.toml`. To use different settings in one world, put a copy in that world's `syncedconfig` folder. On a server, players get the server's settings when they join. In single-player you can also change them in game: open **Mods**, select **TS Floating Base** and click **Config**.

While a server runs, its operators can change them with [commands of TS Common](https://github.com/sjiagc/mc-ts-common/blob/HEAD/doc/user-manual/user-manual.md#changing-settings-while-the-server-runs), such as `/ts:cfg_set ts_floatingbase rocketClearance 0`. They work right away, for everyone.

| Setting | Default | What it does |
|---|---|---|
| `fuelElectricity` | 500 | Electricity from one FB Fuel |
| `fuelBurnBatch` | 4 | Most fuel burned at once when recharging |
| `rechargeBelow` | 100 | The base burns fuel when its electricity falls below this |
| `turnSpeed` | 3.0 | Turning speed, in degrees per tick |
| `maxPlayerPassengers` | 5 | Most players on one base (1 to 5) |
| `maxOtherPassengers` | 4 | Most other mobs on one base (0 to 4) |
| `gaugeFull` | 2000 | Electricity shown as a full gauge on the control panel |
| `rocketClearance` | 8 | How far solid blocks must be away on the side you aim at to fire rockets, in blocks (0 to 16). 0 turns this off |
