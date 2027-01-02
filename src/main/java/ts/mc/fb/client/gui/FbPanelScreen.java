package ts.mc.fb.client.gui;

import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import ts.mc.fb.FbConfig;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbItems;

/**
 * The control panel: a status column (electricity gauge, fuel count, Fuel, Rocket and Misc buttons) next to a chest grid with
 * tabs for the player's own chests 1 to 9. Layout is in GUI pixels from the panel's top-left corner.
 */
public class FbPanelScreen extends AbstractContainerScreen<FbPanelMenu> {
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    // The chest part (vanilla large-chest art) sits to the right of the status column, below the tab row.
    private static final int CHEST_LEFT = FbPanelMenu.GRID_LEFT - 8;
    private static final int CHEST_TOP = FbPanelMenu.GRID_TOP - 18;
    private static final int CHEST_WIDTH = 176;
    private static final int CHEST_HEIGHT = 222;
    private static final int COLUMN_WIDTH = CHEST_LEFT + 4;

    private static final int TAB_WIDTH = 16;
    private static final int TAB_HEIGHT = CHEST_TOP + 2;

    private static final int GAUGE_X = 20;
    private static final int GAUGE_Y = 34;
    private static final int GAUGE_WIDTH = 28;
    private static final int GAUGE_HEIGHT = 86;

    private static final int LABEL_COLOR = 0xFF404040;
    private static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int TAB_COLOR = 0xFF9E9E9E;
    private static final int LIGHT_EDGE = 0xFFFFFFFF;
    private static final int DARK_EDGE = 0xFF555555;
    private static final int BLACK = 0xFF000000;

    private final ItemStack fuelIcon = new ItemStack(FbItems.FUEL.get());
    private Button fuelChestButton;
    private Button rocketChestButton;
    private Button miscChestButton;

    public FbPanelScreen(FbPanelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, CHEST_LEFT + CHEST_WIDTH, CHEST_TOP + CHEST_HEIGHT);
        titleLabelX = FbPanelMenu.GRID_LEFT;
        titleLabelY = CHEST_TOP + 6;
        inventoryLabelX = FbPanelMenu.GRID_LEFT;
        inventoryLabelY = FbPanelMenu.INVENTORY_TOP - 11;
    }

    @Override
    protected void init() {
        super.init();
        fuelChestButton = addRenderableWidget(Button.builder(Component.translatable("ui.ts_floatingbase.panel.fuel_button"),
                        button -> selectChest(FbPanelMenu.FUEL_CHEST))
                .bounds(leftPos + 4, topPos + 172, COLUMN_WIDTH - 8, 20)
                .build());
        rocketChestButton = addRenderableWidget(Button.builder(Component.translatable("ui.ts_floatingbase.panel.rocket_button"),
                        button -> selectChest(FbPanelMenu.ROCKET_CHEST))
                .bounds(leftPos + 4, topPos + 193, COLUMN_WIDTH - 8, 20)
                .build());
        miscChestButton = addRenderableWidget(Button.builder(Component.translatable("ui.ts_floatingbase.panel.misc_button"),
                        button -> selectChest(FbPanelMenu.MISC_CHEST))
                .bounds(leftPos + 4, topPos + 214, COLUMN_WIDTH - 8, 20)
                .build());
        updateButtons();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        fuelChestButton.active = menu.getSelectedChest() != FbPanelMenu.FUEL_CHEST;
        rocketChestButton.active = menu.getSelectedChest() != FbPanelMenu.ROCKET_CHEST;
        miscChestButton.active = menu.getSelectedChest() != FbPanelMenu.MISC_CHEST;
    }

    private void selectChest(int chest) {
        if (chest == menu.getSelectedChest())
            return;
        menu.clickMenuButton(minecraft.player, chest);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, chest);
        updateButtons();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int tab = tabAt(event.x(), event.y());
            if (tab > 0) {
                AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
                selectChest(FbPanelMenu.playerChest(tab));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    /** The number (1 to 9) of the player's own chest whose tab is under the mouse, or 0. */
    private int tabAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - FbPanelMenu.GRID_LEFT;
        double y = mouseY - topPos;
        if (x < 0 || y < 0 || y >= CHEST_TOP)
            return 0;
        int tab = (int) (x / TAB_WIDTH) + 1;
        return tab <= FbEntity.INVENTORY_COUNT ? tab : 0;
    }

    // ---- Drawing -----------------------------------------------------------------------------------------------

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos;
        int y = topPos;

        // Tabs behind the chest; the selected one is drawn on top afterwards so it joins the grid.
        int selected = FbPanelMenu.playerChestNumber(menu.getSelectedChest());
        for (int tab = 1; tab <= FbEntity.INVENTORY_COUNT; ++tab) {
            if (tab != selected)
                drawTab(graphics, tab, false);
        }

        drawPanel(graphics, x, y + CHEST_TOP, COLUMN_WIDTH, CHEST_HEIGHT);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x + CHEST_LEFT, y + CHEST_TOP, 0.0F, 0.0F,
                CHEST_WIDTH, CHEST_HEIGHT, 256, 256);

        if (selected > 0)
            drawTab(graphics, selected, true);

        drawGauge(graphics, x + GAUGE_X, y + GAUGE_Y);
    }

    private void drawTab(GuiGraphicsExtractor graphics, int tab, boolean selected) {
        int x0 = leftPos + FbPanelMenu.GRID_LEFT + (tab - 1) * TAB_WIDTH;
        int y0 = topPos + (selected ? 0 : 2);
        int x1 = x0 + TAB_WIDTH - 1;
        int y1 = topPos + TAB_HEIGHT + (selected ? 2 : 0);
        graphics.fill(x0, y0, x1, y1, selected ? PANEL_COLOR : TAB_COLOR);
        graphics.fill(x0, y0, x1, y0 + 1, BLACK);
        graphics.fill(x0, y0, x0 + 1, y1, BLACK);
        graphics.fill(x1 - 1, y0, x1, y1, BLACK);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, LIGHT_EDGE);
        graphics.fill(x0 + 1, y0 + 1, x0 + 2, y1, LIGHT_EDGE);
    }

    /** A grey panel with vanilla-style bevelled edges. */
    private static void drawPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, BLACK);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PANEL_COLOR);
        graphics.fill(x + 1, y + 1, x + width - 2, y + 3, LIGHT_EDGE);
        graphics.fill(x + 1, y + 1, x + 3, y + height - 2, LIGHT_EDGE);
        graphics.fill(x + 2, y + height - 3, x + width - 1, y + height - 1, DARK_EDGE);
        graphics.fill(x + width - 3, y + 2, x + width - 1, y + height - 1, DARK_EDGE);
    }

    private void drawGauge(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + GAUGE_WIDTH, y + GAUGE_HEIGHT, DARK_EDGE);
        graphics.fill(x + 1, y + 1, x + GAUGE_WIDTH, y + GAUGE_HEIGHT, LIGHT_EDGE);
        graphics.fill(x + 1, y + 1, x + GAUGE_WIDTH - 1, y + GAUGE_HEIGHT - 1, 0xFF373737);
        float fraction = gaugeFraction();
        int inner = GAUGE_HEIGHT - 4;
        int filled = Math.round(inner * fraction);
        if (filled > 0) {
            int bottom = y + GAUGE_HEIGHT - 2;
            graphics.fill(x + 2, bottom - filled, x + GAUGE_WIDTH - 2, bottom, gaugeColor(fraction));
        }
    }

    private float gaugeFraction() {
        FbEntity base = menu.getBase();
        if (base == null)
            return 0.0F;
        return Mth.clamp(base.getElectricity() / FbConfig.GAUGE_FULL.getAsInt(), 0.0F, 1.0F);
    }

    private static int gaugeColor(float fraction) {
        if (fraction > 0.5F)
            return 0xFF3CB043;
        if (fraction > 0.2F)
            return 0xFFE8C21A;
        return 0xFFD03030;
    }

    private String electricityText() {
        FbEntity base = menu.getBase();
        return base == null ? "?" : String.format(Locale.ROOT, "%,d", (int) base.getElectricity());
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int selected = FbPanelMenu.playerChestNumber(menu.getSelectedChest());
        Component gridName = switch (menu.getSelectedChest()) {
            case FbPanelMenu.FUEL_CHEST -> Component.translatable("ui.ts_floatingbase.panel.fuel_chest");
            case FbPanelMenu.ROCKET_CHEST -> Component.translatable("ui.ts_floatingbase.panel.rocket_chest");
            case FbPanelMenu.MISC_CHEST -> Component.translatable("ui.ts_floatingbase.panel.misc_chest");
            default -> Component.translatable("ui.ts_floatingbase.panel.chest", selected);
        };
        graphics.text(font, gridName, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);

        for (int tab = 1; tab <= FbEntity.INVENTORY_COUNT; ++tab) {
            int center = FbPanelMenu.GRID_LEFT + (tab - 1) * TAB_WIDTH + TAB_WIDTH / 2;
            int textY = tab == selected ? 5 : 7;
            // Plain text, like the other labels: centeredText would add a shadow, which blurs the small digits.
            String label = Integer.toString(tab);
            graphics.text(font, label, center - font.width(label) / 2, textY, tab == selected ? LABEL_COLOR : 0xFF2A2A2A, false);
        }

        graphics.text(font, Component.translatable("ui.ts_floatingbase.panel.electricity"), 6, CHEST_TOP + 6, LABEL_COLOR, false);
        int columnCenter = COLUMN_WIDTH / 2;
        String value = electricityText();
        graphics.text(font, value, columnCenter - font.width(value) / 2, GAUGE_Y + GAUGE_HEIGHT + 4, LABEL_COLOR, false);

        graphics.text(font, Component.translatable("ui.ts_floatingbase.panel.fuel"), 6, 142, LABEL_COLOR, false);
        graphics.item(fuelIcon, 8, 153);
        graphics.text(font, "\u00d7 " + menu.getFuelCount(), 28, 157, LABEL_COLOR, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int gx = leftPos + GAUGE_X;
        int gy = topPos + GAUGE_Y;
        if (mouseX >= gx && mouseX < gx + GAUGE_WIDTH && mouseY >= gy && mouseY < gy + GAUGE_HEIGHT) {
            String full = String.format(Locale.ROOT, "%,d", FbConfig.GAUGE_FULL.getAsInt());
            graphics.setTooltipForNextFrame(font,
                    Component.translatable("ui.ts_floatingbase.panel.electricity_tooltip", electricityText(), full), mouseX, mouseY);
        }
    }
}
