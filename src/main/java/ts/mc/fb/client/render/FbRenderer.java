package ts.mc.fb.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.client.FbClientState;
import ts.mc.fb.entity.FbEntity;

public class FbRenderer extends EntityRenderer<FbEntity, FbRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, "textures/entity/fb/fb.png");

    private final FbModel model;

    public FbRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2.0F;
        model = new FbModel(context.bakeLayer(FbModel.LAYER));
    }

    @Override
    public FbRenderState createRenderState() {
        return new FbRenderState();
    }

    @Override
    public void extractRenderState(FbEntity entity, FbRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        LocalPlayer player = Minecraft.getInstance().player;
        state.hideModel = FbClientState.isImmersive() && player != null && entity.hasPassenger(player);
    }

    @Override
    public void submit(FbRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.hideModel) {
            poseStack.pushPose();
            // Same upright transform as vanilla mobs: the model's front (-z) faces where the base is heading.
            poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            submitNodeCollector.submitModel(model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
