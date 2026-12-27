package ts.mc.fb.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import ts.mc.common.advancement.TsAdvancements;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbItems;

/**
 * The mod's advancements, a branch of ts-common's TS tab: TS -> Floating base -> Fuel for floating base -> Light to shrink
 * floating base, Tickets for floating base as a second child of Floating base, and
 * Sight for floating base as a second child of Fuel, followed by Rockets for floating base.
 * Each one gives 10 experience and unlocks the next item's recipe.
 */
public class FbAdvancements extends AdvancementSubProvider {

    public FbAdvancements(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        // In ts-common's TS advancement tab rather than a tab of its own.
        AdvancementHolder fb = Advancement.Builder.advancement()
                .parent(TsAdvancements.root())
                .display(FbItems.FB.get(),
                        Component.translatable("advancements.ts.fb.title"),
                        Component.translatable("advancements.ts.fb.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND_BLOCK, Items.IRON_BLOCK, Items.GOLD_BLOCK))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb")))
                .save(output, id("fb").toString());

        AdvancementHolder fuel = Advancement.Builder.advancement()
                .parent(fb)
                .display(FbItems.FUEL.get(),
                        Component.translatable("advancements.ts.fb_fuel.title"),
                        Component.translatable("advancements.ts.fb_fuel.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FB.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_fuel")))
                .save(output, id("fb_fuel").toString());

        Advancement.Builder.advancement()
                .parent(fuel)
                .display(FbItems.SHRINK_RAY.get(),
                        Component.translatable("advancements.ts.fb_shrink_ray.title"),
                        Component.translatable("advancements.ts.fb_shrink_ray.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FUEL.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_shrink_ray")))
                .save(output, id("fb_shrink_ray").toString());

        // Like Fuel, a child of Floating base earned by getting a Floating Base item; it unlocks the FB Ticket recipe.
        Advancement.Builder.advancement()
                .parent(fb)
                .display(FbItems.TICKET.get(),
                        Component.translatable("advancements.ts.fb_ticket.title"),
                        Component.translatable("advancements.ts.fb_ticket.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FB.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_ticket")))
                .save(output, id("fb_ticket").toString());

        // Like the shrink ray, a child of Fuel earned by getting FB Fuel.
        AdvancementHolder sight = Advancement.Builder.advancement()
                .parent(fuel)
                .display(FbItems.SIGHT.get(),
                        Component.translatable("advancements.ts.fb_sight.title"),
                        Component.translatable("advancements.ts.fb_sight.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FUEL.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_sight")))
                .save(output, id("fb_sight").toString());

        Advancement.Builder.advancement()
                .parent(sight)
                .display(FbItems.ROCKET.get(),
                        Component.translatable("advancements.ts.fb_rocket.title"),
                        Component.translatable("advancements.ts.fb_rocket.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.SIGHT.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_rocket")))
                .save(output, id("fb_rocket").toString());
    }

    /** Advancement IDs are in the ts namespace (ts:fb, ts:fb_fuel, ts:fb_shrink_ray, ts:fb_ticket, ts:fb_rocket, ts:fb_sight, named after their items), like ts-common's root. */
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, path);
    }
}
