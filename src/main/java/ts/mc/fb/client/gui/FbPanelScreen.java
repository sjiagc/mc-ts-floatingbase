package ts.mc.fb.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.client.FbClientState;
import ts.mc.fb.network.FbNetwork;

/**
 * The control panel (Ctrl+P while riding a base): buttons that open the fuel chest and the first three chests.
 * Closes itself when the player leaves the base.
 */
public class FbPanelScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(FloatingBase.MODID, "textures/gui/panel_bg.png");
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 240;
    private static final int CHEST_BUTTON_COUNT = 3;
    private static final int BUTTON_WIDTH = 120;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_SPACING = 24;

    private int left;
    private int top;

    public FbPanelScreen() {
        super(Component.translatable("ui.floatingbase.panel"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        int buttonX = left + 20;
        int buttonY = top + 40;

        addRenderableWidget(Button.builder(Component.translatable("ui.floatingbase.panel.fuel_chest"),
                        button -> ClientPacketDistributor.sendToServer(new FbNetwork.OpenFuelInventory()))
                .bounds(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
        for (int i = 0; i < CHEST_BUTTON_COUNT; ++i) {
            int index = i;
            addRenderableWidget(Button.builder(Component.translatable("ui.floatingbase.panel.chest", i + 1),
                            button -> ClientPacketDistributor.sendToServer(new FbNetwork.OpenInventory(index)))
                    .bounds(buttonX, buttonY + BUTTON_SPACING * (i + 1), BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build());
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, 0.0F, 0.0F,
                PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.centeredText(font, title, width / 2, top + 16, 0xFFFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (!FbClientState.isPlayerRidingFb())
            onClose();
    }
}
