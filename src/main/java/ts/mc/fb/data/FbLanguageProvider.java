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
        add("itemGroup.ts_floatingbase", "Floating Base");
        addItem(FbItems.FB, "Floating Base");
        addItem(FbItems.FUEL, "FB Fuel");
        addItem(FbItems.SHRINK_RAY, "FB Shrink Ray");
        addItem(FbItems.TICKET, "FB Ticket");
        addItem(FbItems.ROCKET, "FB Rocket");
        addItem(FbItems.SIGHT, "FB Sight");
        add("message.ts_floatingbase.ticket.boarded", "%s boarded the floating base");
        add("message.ts_floatingbase.ticket.got_off", "%s got off the floating base");
        add("message.ts_floatingbase.ticket.no_base", "No floating base with a free seat for %s within 16 blocks");
        add("message.ts_floatingbase.ticket.cannot_board", "%s can't ride a floating base");
        add("message.ts_floatingbase.ticket.point_at_mob", "Point at a mob on the floating base to let it off");
        add("item.ts_floatingbase.fb.stored_electricity", "Electricity: %s");
        add("item.ts_floatingbase.fb.stored_fuel", "Fuel: %s");
        add("item.ts_floatingbase.fb.stored_rockets", "Rockets: %s");
        add("item.ts_floatingbase.fb.stored_misc", "Misc: %s");
        add(FbEntities.BASE.get(), "Floating Base");
        add(FbEntities.ROCKET.get(), "FB Rocket");

        add("advancements.ts.fb.title", "Floating base");
        add("advancements.ts.fb.descr", "Make a floating base");
        add("advancements.ts.fb_fuel.title", "Fuel for floating base");
        add("advancements.ts.fb_fuel.descr", "Produce fuel for floating base");
        add("advancements.ts.fb_shrink_ray.title", "Light to shrink floating base");
        add("advancements.ts.fb_shrink_ray.descr", "Create light to break floating base to item");
        add("advancements.ts.fb_ticket.title", "Tickets for floating base");
        add("advancements.ts.fb_ticket.descr", "Make tickets to take mobs on board floating base");
        add("advancements.ts.fb_rocket.title", "Rockets for floating base");
        add("advancements.ts.fb_rocket.descr", "Make rockets shaped like a cat's paw");
        add("advancements.ts.fb_sight.title", "Sight for floating base");
        add("advancements.ts.fb_sight.descr", "Aim and fire rockets from floating base");

        add("ui.ts_floatingbase.panel", "Floating Base Panel");
        add("ui.ts_floatingbase.panel.fuel_chest", "Fuel Chest");
        add("ui.ts_floatingbase.panel.rocket_chest", "Rocket Chest");
        add("ui.ts_floatingbase.panel.misc_chest", "Misc Chest");
        add("ui.ts_floatingbase.panel.fuel_button", "Fuel");
        add("ui.ts_floatingbase.panel.rocket_button", "Rocket");
        add("ui.ts_floatingbase.panel.misc_button", "Misc");
        add("ui.ts_floatingbase.panel.chest", "Chest %s");
        add("ui.ts_floatingbase.panel.electricity", "Electricity");
        add("ui.ts_floatingbase.panel.electricity_tooltip", "Electricity: %s / %s");
        add("ui.ts_floatingbase.panel.fuel", "Fuel");

        add("key.category.ts_floatingbase.fb", "Floating Base");
        add("key.ts_floatingbase.rise", "Rise");
        add("key.ts_floatingbase.immersive", "Toggle Immersive View");
        add("key.ts_floatingbase.panel", "Open Control Panel");
        add("key.ts_floatingbase.auto_landing", "Auto Land");
        add("key.ts_floatingbase.fire_rocket", "Fire Rocket");
        add("key.ts_floatingbase.zoom", "Zoom In While Aiming");
        add("message.ts_floatingbase.fire_rocket.no_rocket", "No FB Rockets in the rocket chest");
        add("message.ts_floatingbase.fire_rocket.no_power", "Not enough electricity to fire a rocket: %s needed, %s left");
        add("message.ts_floatingbase.fire_rocket.too_close", "Too close to blocks to fire a rocket: %s blocks away, %s needed");
        add("message.ts_floatingbase.shrink.occupied", "Can't shrink a floating base with players or mobs on board");
        add("message.ts_floatingbase.get_off.tap", "To get off, tap Sneak instead of holding it");
        add("message.ts_floatingbase.get_off.wait", "The base has just come down: wait a moment, then tap Sneak to get off");
        add("message.ts_floatingbase.fuel.low", "Low fuel: %s FB Fuel left");
        add("message.ts_floatingbase.fuel.empty", "Out of fuel: %s electricity left");
        add("message.ts_floatingbase.auto_land.start", "Auto-landing: descending until the base touches ground or water");
        add("message.ts_floatingbase.auto_land.cancelled", "Auto-landing cancelled");
        add("message.ts_floatingbase.auto_land.done", "Landed");

        add("ts_floatingbase.configuration.title", "Floating Base Settings");
        add("ts_floatingbase.configuration.section.ts_floatingbase.synced.toml", "Floating Base Settings");
        add("ts_floatingbase.configuration.section.ts_floatingbase.synced.toml.title", "Floating Base Settings");
        add("ts_floatingbase.configuration.fuelElectricity", "Electricity per Fuel");
        add("ts_floatingbase.configuration.fuelBurnBatch", "Fuel Burned at Once");
        add("ts_floatingbase.configuration.rechargeBelow", "Recharge Below");
        add("ts_floatingbase.configuration.turnSpeed", "Turn Speed");
        add("ts_floatingbase.configuration.maxPlayerPassengers", "Max Players");
        add("ts_floatingbase.configuration.maxOtherPassengers", "Max Other Mobs");
        add("ts_floatingbase.configuration.gaugeFull", "Gauge Full At");
        add("ts_floatingbase.configuration.rocketClearance", "Rocket Clearance");
    }
}
