# 7. Data and art

Previous: [Client](06-client.md) · [Contents](design.md) · Next: [Maintenance](08-maintenance.md)

## Data generation

[FbDataGenerators](../../src/main/java/ts/mc/fb/data/FbDataGenerators.java) connects four generators to `runData` ([PLT-11](../spec/01-platform.md#data-generation)):

| Class | Makes | Event |
|---|---|---|
| [FbRecipeProvider](../../src/main/java/ts/mc/fb/data/FbRecipeProvider.java) | Recipes and their recipe book unlocks | `GatherDataRegistryEntriesEvent` |
| [FbAdvancements](../../src/main/java/ts/mc/fb/data/FbAdvancements.java) | Advancements | `GatherDataRegistryEntriesEvent` |
| [FbModelProvider](../../src/main/java/ts/mc/fb/data/FbModelProvider.java) | Item models | `GatherDataEvent.Client` |
| [FbLanguageProvider](../../src/main/java/ts/mc/fb/data/FbLanguageProvider.java) | English texts | `GatherDataEvent.Client` |

- **Namespaces:** `gatherFor` gets both. With only the mod ID, everything in `ts` would be left out without an error.
- **Recipe IDs:** `FbRecipeProvider.id` makes them, and `FbAdvancements` uses the same method for the recipes it unlocks, so the two can't differ.
- **TS tabs:** recipes are saved through ts-common's `TsRecipeOutput`, and the top advancement is a child of `TsAdvancements.root()` ([PLT-10](../spec/01-platform.md#the-ts-common-library)). Nothing else in this mod knows about the tabs.
- **Item models:** `getKnownItems` is limited to this mod's items, because ts-common has one in `ts` too.

After a change, run `./gradlew runData` and commit `src/generated/resources`. Don't edit those files by hand.

## Art scripts

The scripts are in `tools/catbus`, need only Python's standard library, and are run from the project's root. [Art](../spec/09-art.md) specifies their results.

| Script | Writes |
|---|---|
| `gen_catbus.py` | `fb.png`, `FbModel.java`, `FbWireframe.java` |
| `gen_rocket.py` | `fb_rocket.png` (texture and icon), `aim_crosshair.png`, `FbRocketModel.java` |
| `gen_fb_icon.py`, `gen_ticket_icon.py`, `gen_sight_icon.py` | One icon each |
| `gen_mod_icon.py` | `ts_floatingbase.png`, from the Floating Base icon and ts-common's TS icon in `../mc-ts-common` |

Never edit the three generated Java classes by hand.

**How `gen_catbus.py` works:**

1. `PARTS` lists every box by its two corners and a style. Loops add ears, posts, paws, seats and carpets.
2. Boxes are sorted by the height of their texture area and packed into rows.
3. `style_painters` gives each style a painter for the front and one for the other faces. Random grain uses a fixed seed, so an unchanged script writes unchanged files.
4. The model class is written from the boxes.
5. The wireframe is built from the same `PARTS`, by name, so it follows the model. It picks out outlines instead of drawing every box edge.

`gen_rocket.py` works the same way for the rocket. Icons are maps with one letter per pixel, except the ticket's, which is drawn step by step.
