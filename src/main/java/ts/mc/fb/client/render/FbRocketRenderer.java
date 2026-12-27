package ts.mc.fb.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbRocketEntity;

public class FbRocketRenderer extends EntityRenderer<FbRocketEntity, FbRocketRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, "textures/entity/fb/fb_rocket.png");

    // The model is 21 px long; this makes the rocket exactly 1 block (16 px) long.
    private static final float SCALE = 16.0F / 21.0F;

    private final FbRocketModel model;

    public FbRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new FbRocketModel(context.bakeLayer(FbRocketModel.LAYER));
    }

    @Override
    public FbRocketRenderState createRenderState() {
        return new FbRocketRenderState();
    }

    @Override
    public void extractRenderState(FbRocketEntity entity, FbRocketRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
    }

    @Override
    public void submit(FbRocketRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        // No move up to the centre: the rocket's position is its centre.
        // Projectiles' yaw and pitch run the other way from other entities' (see Projectile.updateRotation), so this
        // isn't FbRenderer's transform. The toes (-z) end up pointing where the rocket is flying.
        poseStack.rotateDegrees(Axis.YP, 180.0F + state.yRot);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
        poseStack.scale(-SCALE, -SCALE, SCALE);
        submitNodeCollector.submitModel(model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
