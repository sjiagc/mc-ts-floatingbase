package ts.mc.fb.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbItems;

/**
 * The mod's advancement tab: Floating base -> Fuel for floating base -> Light to shrink floating base.
 * Each one gives 10 experience and unlocks the next item's recipe.
 */
public class FbAdvancements extends AdvancementSubProvider {

    public FbAdvancements(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        AdvancementHolder fb = Advancement.Builder.advancement()
                .rootDisplay(FbItems.FB.get(),
                        Component.translatable("advancements.floatingbase.fb.title"),
                        Component.translatable("advancements.floatingbase.fb.descr"),
                        Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, "background/advancement"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND_BLOCK, Items.IRON_BLOCK, Items.GOLD_BLOCK))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(recipe("fb")))
                .save(output, id("fb").toString());

        AdvancementHolder fuel = Advancement.Builder.advancement()
                .parent(fb)
                .display(FbItems.FUEL.get(),
                        Component.translatable("advancements.floatingbase.fuel.title"),
                        Component.translatable("advancements.floatingbase.fuel.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FB.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(recipe("fuel")))
                .save(output, id("fuel").toString());

        Advancement.Builder.advancement()
                .parent(fuel)
                .display(FbItems.SHRINK_RAY.get(),
                        Component.translatable("advancements.floatingbase.shrink_ray.title"),
                        Component.translatable("advancements.floatingbase.shrink_ray.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FUEL.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(recipe("shrink_ray")))
                .save(output, id("shrink_ray").toString());
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(FloatingBase.MODID, path);
    }

    private static ResourceKey<Recipe<?>> recipe(String path) {
        return ResourceKey.create(Registries.RECIPE, id(path));
    }
}
