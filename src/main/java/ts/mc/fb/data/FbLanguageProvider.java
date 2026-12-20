package ts.mc.fb.data;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbItems;

/** English (en_us) names and text. */
public class FbLanguageProvider extends LanguageProvider {

    public FbLanguageProvider(PackOutput output) {
        super(output, FloatingBase.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.floatingbase", "Floating Base");
        addItem(FbItems.FB, "Floating Base");
        addItem(FbItems.FUEL, "FB Fuel");
        addItem(FbItems.SHRINK_RAY, "FB Shrink Ray");
        addItem(FbItems.TICKET, "FB Ticket");
        add("message.floatingbase.ticket.boarded", "%s boarded the floating base");
        add("message.floatingbase.ticket.got_off", "%s got off the floating base");
        add("message.floatingbase.ticket.no_base", "No floating base with a free seat for %s within 16 blocks");
        add("message.floatingbase.ticket.cannot_board", "%s can't ride a floating base");
        add("message.floatingbase.ticket.point_at_mob", "Point at a mob on the floating base to let it off");
        add("item.floatingbase.fb.stored_electricity", "Electricity: %s");
        add("item.floatingbase.fb.stored_fuel", "Fuel: %s");
        add("item.floatingbase.fb.stored_tnt", "TNT: %s");
        add(FbEntities.BASE.get(), "Floating Base");

        add("advancements.floatingbase.fb.title", "Floating base");
        add("advancements.floatingbase.fb.descr", "Make a floating base");
        add("advancements.floatingbase.fuel.title", "Fuel for floating base");
        add("advancements.floatingbase.fuel.descr", "Produce fuel for floating base");
        add("advancements.floatingbase.shrink_ray.title", "Light to shrink floating base");
        add("advancements.floatingbase.shrink_ray.descr", "Create light to break floating base to item");
        add("advancements.floatingbase.ticket.title", "Tickets for floating base");
        add("advancements.floatingbase.ticket.descr", "Make tickets to take mobs on board floating base");

        add("ui.floatingbase.panel", "Floating Base Panel");
        add("ui.floatingbase.panel.fuel_chest", "Fuel Chest");
        add("ui.floatingbase.panel.tnt_chest", "TNT Chest");
        add("ui.floatingbase.panel.chest", "Chest %s");
        add("ui.floatingbase.panel.electricity", "Electricity");
        add("ui.floatingbase.panel.electricity_tooltip", "Electricity: %s / %s");
        add("ui.floatingbase.panel.fuel", "Fuel");

        add("key.category.floatingbase.fb", "Floating Base");
        add("key.floatingbase.rise", "Rise");
        add("key.floatingbase.immersive", "Toggle Immersive View");
        add("key.floatingbase.panel", "Open Control Panel");
        add("key.floatingbase.auto_landing", "Auto Land");
        add("key.floatingbase.throw_tnt", "Throw TNT");
        add("message.floatingbase.drop_tnt.too_low", "Too low to throw TNT: %s blocks above the surface, %s needed");
        add("message.floatingbase.drop_tnt.no_tnt", "No TNT in the TNT chest");
        add("message.floatingbase.drop_tnt.no_power", "Not enough electricity to throw TNT: %s needed, %s left");
        add("message.floatingbase.auto_land.start", "Auto-landing: descending until the base touches ground or water");
        add("message.floatingbase.auto_land.cancelled", "Auto-landing cancelled");
        add("message.floatingbase.auto_land.done", "Landed");

        add("floatingbase.configuration.title", "Floating Base Settings");
        add("floatingbase.configuration.section.floatingbase.synced.toml", "Floating Base Settings");
        add("floatingbase.configuration.section.floatingbase.synced.toml.title", "Floating Base Settings");
        add("floatingbase.configuration.fuelElectricity", "Electricity per Fuel");
        add("floatingbase.configuration.fuelBurnBatch", "Fuel Burned at Once");
        add("floatingbase.configuration.rechargeBelow", "Recharge Below");
        add("floatingbase.configuration.turnSpeed", "Turn Speed");
        add("floatingbase.configuration.maxPlayerPassengers", "Max Players");
        add("floatingbase.configuration.maxOtherPassengers", "Max Other Mobs");
        add("floatingbase.configuration.gaugeFull", "Gauge Full At");
    }
}
