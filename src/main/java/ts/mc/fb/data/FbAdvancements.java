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
 * floating base, and Tickets for floating base as a second child of Floating base.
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
                        Component.translatable("advancements.floatingbase.fb.title"),
                        Component.translatable("advancements.floatingbase.fb.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND_BLOCK, Items.IRON_BLOCK, Items.GOLD_BLOCK))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb")))
                .save(output, id("fb").toString());

        AdvancementHolder fuel = Advancement.Builder.advancement()
                .parent(fb)
                .display(FbItems.FUEL.get(),
                        Component.translatable("advancements.floatingbase.fuel.title"),
                        Component.translatable("advancements.floatingbase.fuel.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FB.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_fuel")))
                .save(output, id("fuel").toString());

        Advancement.Builder.advancement()
                .parent(fuel)
                .display(FbItems.SHRINK_RAY.get(),
                        Component.translatable("advancements.floatingbase.shrink_ray.title"),
                        Component.translatable("advancements.floatingbase.shrink_ray.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FUEL.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_shrink_ray")))
                .save(output, id("shrink_ray").toString());

        // Like Fuel, a child of Floating base earned by getting a Floating Base item; it unlocks the FB Ticket recipe.
        Advancement.Builder.advancement()
                .parent(fb)
                .display(FbItems.TICKET.get(),
                        Component.translatable("advancements.floatingbase.ticket.title"),
                        Component.translatable("advancements.floatingbase.ticket.descr"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("floatingbase", InventoryChangeTrigger.TriggerInstance.hasItems(FbItems.FB.get()))
                .rewards(AdvancementRewards.Builder.experience(10).addRecipe(FbRecipeProvider.id("fb_ticket")))
                .save(output, id("ticket").toString());
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(FloatingBase.MODID, path);
    }
}
