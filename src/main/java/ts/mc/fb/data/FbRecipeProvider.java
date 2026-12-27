package ts.mc.fb.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import ts.mc.common.data.TsRecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbItems;

/**
 * Crafting recipes, shown in the recipe book's TS tab from ts-common (see {@link TsRecipeOutput}). Each recipe also gets a recipe-book unlock with the same condition as its story advancement
 * in {@link FbAdvancements}.
 */
public class FbRecipeProvider extends RecipeProvider {

    public FbRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput, FloatingBase.MODID);
    }

    @Override
    protected void buildRecipes() {
        // All of the mod's recipes show in the recipe book's TS tab.
        RecipeOutput tsOutput = new TsRecipeOutput(output);
        shaped(RecipeCategory.TRANSPORTATION, FbItems.FB.get())
                .group("ts:fb")
                .pattern("gDg")
                .pattern("DiD")
                .pattern("gDg")
                .define('D', Items.DIAMOND_BLOCK)
                .define('i', Items.IRON_BLOCK)
                .define('g', Items.GOLD_BLOCK)
                .unlockedBy("has_ingredients", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND_BLOCK, Items.IRON_BLOCK, Items.GOLD_BLOCK))
                .save(tsOutput, id("fb"));

        shaped(RecipeCategory.MISC, FbItems.FUEL.get())
                .group("ts:fb_fuel")
                .pattern(" R ")
                .pattern("ClC")
                .pattern("CCC")
                .define('R', Items.REDSTONE)
                .define('l', Items.LAPIS_LAZULI)
                .define('C', Items.COAL)
                .unlockedBy("has_fb", has(FbItems.FB.get()))
                .save(tsOutput, id("fb_fuel"));

        shaped(RecipeCategory.TOOLS, FbItems.SHRINK_RAY.get())
                .group("ts:fb_shrink_ray")
                .pattern(" L ")
                .pattern("lRl")
                .pattern(" f ")
                .define('L', Items.COPPER_LANTERN.weathering().unaffected())
                .define('R', Items.REDSTONE)
                .define('l', Items.LAPIS_LAZULI)
                .define('f', FbItems.FUEL.get())
                .unlockedBy("has_fuel", has(FbItems.FUEL.get()))
                .save(tsOutput, id("fb_shrink_ray"));

        shaped(RecipeCategory.TRANSPORTATION, FbItems.TICKET.get())
                .group("ts:fb_ticket")
                .pattern("pep")
                .pattern("pdp")
                .pattern("pep")
                .define('p', Items.PAPER)
                .define('e', Items.EMERALD)
                .define('d', Items.DIAMOND)
                .unlockedBy("has_fb", has(FbItems.FB.get()))
                .save(tsOutput, id("fb_ticket"));

        shaped(RecipeCategory.COMBAT, FbItems.SIGHT.get())
                .group("ts:fb_sight")
                .pattern("C C")
                .pattern("GDG")
                .pattern("IRI")
                .define('C', Items.COPPER_BLOCK.weathering().unaffected())
                .define('G', Items.GOLD_BLOCK)
                .define('D', Items.DIAMOND_BLOCK)
                .define('I', Items.IRON_BLOCK)
                .define('R', Items.REDSTONE_BLOCK)
                .unlockedBy("has_fuel", has(FbItems.FUEL.get()))
                .save(tsOutput, id("fb_sight"));

        // One TNT per rocket, since a rocket explodes like TNT.
        shaped(RecipeCategory.COMBAT, FbItems.ROCKET.get())
                .group("ts:fb_rocket")
                .pattern("T")
                .pattern("F")
                .define('T', Items.TNT)
                .define('F', Items.FIREWORK_ROCKET)
                .unlockedBy("has_sight", has(FbItems.SIGHT.get()))
                .save(tsOutput, id("fb_rocket"));
    }

    /**
     * Recipe IDs are in the items' namespace and named after the item they make: ts:fb, ts:fb_fuel, ts:fb_shrink_ray,
     * ts:fb_ticket, ts:fb_rocket, ts:fb_sight. {@link FbAdvancements} unlocks them by these IDs.
     */
    static ResourceKey<Recipe<?>> id(String path) {
        return ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, path));
    }
}
