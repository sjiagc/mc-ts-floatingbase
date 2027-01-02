# 6. Client

Previous: [Panel and storage](05-panel-and-storage.md) · [Contents](design.md) · Next: [Data and art](07-data-and-art.md)

## State

[FbClientState](../../src/main/java/ts/mc/fb/client/FbClientState.java) holds the one client setting, immersive view, and helpers that find the base the local player is on.

## Keys

[FbKeyBindings](../../src/main/java/ts/mc/fb/client/FbKeyBindings.java) handles keys in three ways:

| Keys | How | Why |
|---|---|---|
| Rise, Immersive view, Panel, Auto Land | `KeyAction` calls back when a key goes down or comes up | Rise needs both; the others act once per press |
| Fire Rocket | Counted with `consumeClick` | A click shorter than a tick still counts ([CLI-2](../spec/07-client.md#keys)) |
| Zoom | Asked with `isZoomDown` | It is simply held |

- **The context `WITH_SIGHT`** makes the mouse bindings active only when `canFireRockets` is true ([CLI-3](../spec/07-client.md#keys)). NeoForge gives a Ctrl + click only to bindings with the Ctrl modifier, so an active binding hides vanilla's attack.
- **Stuck zoom:** an inactive binding misses the button's release, so `onClientTick` resets it ([CLI-4](../spec/07-client.md#keys)).
- **Auto Land's key name** is `auto_landing`. It was `auto_land` when the key was Ctrl + S; the new name keeps saved options from bringing the old key back.

## Sneak

`FbClientEvents.onMovementInputUpdate` in [FbClientEvents](../../src/main/java/ts/mc/fb/client/FbClientEvents.java) runs after the game has read the keys and before it uses them. It implements the table in [CLI-6](../spec/07-client.md#sneak). This is for the driver:

```mermaid
stateDiagram-v2
    [*] --> Up
    Up --> Sinking: pressed, not safe
    Up --> Waiting: pressed where it's safe
    Waiting --> Sinking: held for HOLD_TICKS, or no longer safe
    Waiting --> Up: released, get off unless locked
    Sinking --> Up: released
```

- **States:** `sneakSinking` is the state Sinking, and `holdTicks` above 0 is Waiting. In Sinking, `setSinking` tells the base. On the ground that moves nothing, but the press can't get the driver off any more.
- **Lock:** `lockTicks` is set to `LOCK_TICKS` in every tick in which getting off isn't safe or the base is diving, and counts down otherwise ([CLI-7](../spec/07-client.md#sneak)). So landing needs no check of its own. `lockTicksAtPress` keeps its value from when Sneak was pressed.
- **The input:** the driver's Sneak is always taken out of it, and getting off is a request to the server (`get_off`). For passengers, Sneak is only taken out where getting off isn't safe.

## Auto-landing

The logic is in [FbEntity](../../src/main/java/ts/mc/fb/entity/FbEntity.java), because it is part of the driver's input:

- `setAutoLanding` starts or cancels it. The first `updateAutoLanding` afterwards records the keys that are already held ([CLI-11](../spec/07-client.md#auto-landing)).
- `drive` picks the sinking speed with `isNearLandingSurface` ([CLI-9](../spec/07-client.md#auto-landing)).
- `hasLanded` ends it ([CLI-10](../spec/07-client.md#auto-landing)).

`FbKeyBindings` compares `isAutoLanding` with the last tick to notice that it ended, and asks `didAutoLandingTouchDown` which message to show ([CLI-12](../spec/07-client.md#auto-landing)). Only the driver's client moves the base, so the server never needs to know.

## Aiming

[FbAiming](../../src/main/java/ts/mc/fb/client/FbAiming.java) is based on `isAiming` and `isZooming`, which are worked out afresh each time rather than stored.

| Effect | Hook |
|---|---|
| Crosshair ([CLI-14](../spec/07-client.md#aiming)) | `RegisterGuiLayersEvent.wrapLayer` around vanilla's crosshair. The check for a hidden HUD is inside vanilla's layer, so it's repeated here |
| Zoom ([CLI-15](../spec/07-client.md#aiming)) | `ComputeFovModifierEvent` |
| Slower turning ([CLI-16](../spec/07-client.md#aiming)) | `CalculatePlayerTurnEvent` |

## HUD and fog

`FbClientEvents` cancels the `AIR_LEVEL` layer and moves the water fog in `ViewportEvent.RenderFog` ([CLI-19](../spec/07-client.md#hud-and-fog)). Its `onMount` turns immersive view off when the local player gets off ([CLI-17](../spec/07-client.md#immersive-view)).

## Drawing the base

[FbRenderer](../../src/main/java/ts/mc/fb/client/render/FbRenderer.java) copies what it needs into [FbRenderState](../../src/main/java/ts/mc/fb/client/render/FbRenderState.java) in `extractRenderState`, then draws in `submit` ([CLI-20](../spec/07-client.md#drawing-the-base)). `wireframe` is set only if immersive view is on and the local player is on this base. In that case `drawWireframe` draws the lines in [FbWireframe](../../src/main/java/ts/mc/fb/client/render/FbWireframe.java) instead of [FbModel](../../src/main/java/ts/mc/fb/client/render/FbModel.java), with the same transform, so they line up ([CLI-18](../spec/07-client.md#immersive-view)).
