# 7. Client

Previous: [Panel and storage](06-panel.md) · [Contents](spec.md) · Next: [Settings and texts](08-settings-and-texts.md)

## Keys

**CLI-1.** These keys are in the "Floating Base" category of the Key Binds screen, and players can change them:

| Name | Default | Works for | Does |
|---|---|---|---|
| Rise | Space | The driver | Rises while held |
| Toggle Immersive View | Ctrl + I | Anyone on board | See [Immersive view](#immersive-view) |
| Open Control Panel | Ctrl + P | Anyone on board | Sends `open_panel` |
| Auto Land | Ctrl + L | The driver | See [Auto-landing](#auto-landing) |
| Fire Rocket | Ctrl + left mouse button | Anyone on board with an FB Sight in the main hand | Sends `fire_rocket` for each click |
| Zoom In While Aiming | Ctrl + right mouse button | The same | See [Aiming](#aiming) |

Driving uses vanilla's movement keys, and sinking uses vanilla's Sneak key.

**CLI-2.** Keys do nothing while a screen is open. Fire Rocket counts clicks, so a click shorter than a tick still fires.

**CLI-3.** The two mouse bindings are active only on a base with an FB Sight in the main hand. They then take the click, so it doesn't also hit, break or use anything. **Why:** Ctrl is also vanilla's Sprint key. If the bindings were active everywhere, players sprinting on foot couldn't attack.

**CLI-4.** When the bindings stop being active, the zoom key must be reset to "not pressed", because it misses its release.

**CLI-5.** Ctrl + L must not also open the Advancements screen (L). NeoForge takes care of this when the binding uses the Ctrl modifier.

## Sneak

**CLI-6.** What Sneak does depends on who presses it and where the base is. "Safe" is defined in [PAS-21](04-passengers.md#getting-off). A tap is a press shorter than 10 ticks; a longer one is a hold.

| | On the ground | At the water's surface | In the air, under water or in lava |
|---|---|---|---|
| **Driver** | Tap: gets off. Hold: nothing | Tap: gets off. Hold: dives | Sinks at once, while held |
| **Passenger** | Gets off | Gets off | Nothing |

**CLI-7. Lock.** For 40 ticks (2 seconds) after the base was last in a place where getting off isn't safe, or was last diving because of Sneak, a tap doesn't get the driver off. What counts is when Sneak was pressed, not when it was released. **Why:** the driver comes down with short presses of Sneak, and the first one after landing would otherwise throw them off. The lock also follows auto-landing and driving off an edge. It starts at 0 when the player boards, and doesn't apply to passengers.

Once a press of Sneak has started sinking the base, it keeps sinking it until it is released, and it never lets the driver off, even if the base lands.

**CLI-8.** The driver's Sneak never reaches the game: the client always removes it from the movement input, and sends `get_off` when a tap ends where it's safe, outside the lock, with no screen open. For a passenger, it's removed only where getting off isn't safe, so the game doesn't predict it. Two overlay messages help the driver:

| When | Message |
|---|---|
| A tap ends within the lock | `get_off.wait` |
| A press on the ground becomes a hold | `get_off.tap` |

## Auto-landing

**CLI-9.** Ctrl + L starts auto-landing for the driver, or cancels it. While it's on:

- the base sinks at the normal sinking speed (−1 as input, [VEH-9](03-base.md#movement));
- it slows to −0.15 when there is something to land on within 1.5 blocks: a collision below the hitbox, or any fluid below its middle (checked every 0.25 blocks).

**CLI-10.** It ends when the base touches something: it rests on something ([PAS-21](04-passengers.md#getting-off)), or touches water or lava.

**CLI-11.** It is also cancelled by Rise, by Sink, and by pressing a driving or turning key. A key already held when it started doesn't cancel it until it has been released and pressed again, or changed to the opposite direction.

**CLI-12.** It shows an overlay message when it starts (`auto_land.start`), ends by touching down (`auto_land.done`), or is cancelled (`auto_land.cancelled`). It exists only on the driver's client and isn't saved.

## Aiming

**CLI-13.** A player is aiming while they hold Ctrl in first person, on a base, with an FB Sight in the main hand and no screen open.

**CLI-14.** While aiming, the crosshair is replaced by the 21 × 21 sprite `ts:hud/aim_crosshair`, centred, drawn like vanilla's so that it inverts the colours behind it. It is hidden along with the HUD (F1).

**CLI-15.** Holding the right mouse button while aiming zooms in 4 times. Things must be exactly 4 times larger at any field-of-view setting, so divide the tangent of half the angle by 4, not the angle. Use the field-of-view modifier, so vanilla smooths it and the held item isn't magnified.

**CLI-16.** While zoomed in, the view turns 4 times more slowly. Vanilla turns by (sensitivity × 0.6 + 0.2)³, so divide the part in brackets by the cube root of 4.

## Immersive view

**CLI-17.** Immersive view shows the base as a wireframe to its own passengers, so it doesn't block their view. Only the player who turned it on sees it, and only for the base they're on. It turns off when they get off, and isn't saved.

**CLI-18.** The wireframe is opaque `#00FF00` with the game's normal line width, drawn from the [line list](09-art.md#wireframe).

## HUD and fog

**CLI-19.** On a base, the player's client:

- hides the air bubbles, since they would always be full;
- moves the water fog out to where the render distance's fog is, including for sky and clouds. Vanilla's water fog ends 24 to 96 blocks away. The fog's colour, the water overlay and lava fog don't change.

## Drawing the base

**CLI-20.** The base is drawn from the [model](09-art.md#the-base-model) with the texture `ts:textures/entity/fb/fb.png`, in this order: turn 180° − yaw around y, scale by (−1, −1, 1), move by (0, −1.501, 0). This is vanilla's transform for mobs. The yaw is smoothed between ticks. The shadow radius is 2.5.

**CLI-21.** The rocket is drawn with the texture `ts:textures/entity/fb/fb_rocket.png`: turn 180° + yaw around y, turn by the pitch around x, scale by (−16/21, −16/21, 16/21). There's no upward move, because its position is its centre. The signs differ from the base's because projectiles' angles run the other way. It has no shadow.
