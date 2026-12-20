package ts.mc.fb.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbItems;

/**
 * Crafting recipes. Each recipe also gets a recipe-book unlock with the same condition as its story advancement
 * in {@link FbAdvancements}.
 */
public class FbRecipeProvider extends RecipeProvider {

    public FbRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput, FloatingBase.MODID);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.TRANSPORTATION, FbItems.FB.get())
                .group("floatingbase:fb")
                .pattern("gDg")
                .pattern("DiD")
                .pattern("gDg")
                .define('D', Items.DIAMOND_BLOCK)
                .define('i', Items.IRON_BLOCK)
                .define('g', Items.GOLD_BLOCK)
                .unlockedBy("has_ingredients", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND_BLOCK, Items.IRON_BLOCK, Items.GOLD_BLOCK))
                .save(output, id("fb"));

        shaped(RecipeCategory.MISC, FbItems.FUEL.get())
                .group("floatingbase:fuel")
                .pattern(" R ")
                .pattern("ClC")
                .pattern("CCC")
                .define('R', Items.REDSTONE)
                .define('l', Items.LAPIS_LAZULI)
                .define('C', Items.COAL)
                .unlockedBy("has_fb", has(FbItems.FB.get()))
                .save(output, id("fuel"));

        shaped(RecipeCategory.TOOLS, FbItems.SHRINK_RAY.get())
                .group("floatingbase:shrink_ray")
                .pattern(" L ")
                .pattern("lRl")
                .pattern(" f ")
                .define('L', Items.LANTERN)
                .define('R', Items.REDSTONE)
                .define('l', Items.LAPIS_LAZULI)
                .define('f', FbItems.FUEL.get())
                .unlockedBy("has_fuel", has(FbItems.FUEL.get()))
                .save(output, id("shrink_ray"));

        shaped(RecipeCategory.TRANSPORTATION, FbItems.TICKET.get())
                .group("floatingbase:fb_ticket")
                .pattern("pep")
                .pattern("pdp")
                .pattern("pep")
                .define('p', Items.PAPER)
                .define('e', Items.EMERALD)
                .define('d', Items.DIAMOND)
                .unlockedBy("has_fb", has(FbItems.FB.get()))
                .save(output, id("fb_ticket"));
    }

    // Recipe IDs stay in the mod's namespace (floatingbase:fb, ...) even though the items are ts:, so the
    // advancements that unlock them keep working. Without an explicit ID a recipe is named after its result.
    private static ResourceKey<Recipe<?>> id(String path) {
        return ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(FloatingBase.MODID, path));
    }
}
