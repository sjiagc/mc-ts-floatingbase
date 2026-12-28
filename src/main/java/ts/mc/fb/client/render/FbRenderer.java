package ts.mc.fb.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.client.FbClientState;
import ts.mc.fb.entity.FbEntity;

public class FbRenderer extends EntityRenderer<FbEntity, FbRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, "textures/entity/fb/fb.png");

    // Opaque #00FF00.
    private static final int WIREFRAME_COLOR = 0xFF00FF00;

    private final FbModel model;

    public FbRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2.5F;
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
        state.wireframe = FbClientState.isImmersive() && player != null && entity.hasPassenger(player);
    }

    @Override
    public void submit(FbRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        // Same upright transform as vanilla mobs: the model's front (-z) faces where the base is heading.
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        if (state.wireframe) {
            float lineWidth = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> drawWireframe(pose, buffer, lineWidth));
        } else {
            submitNodeCollector.submitModel(model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void drawWireframe(PoseStack.Pose pose, VertexConsumer buffer, float lineWidth) {
        Vector3f direction = new Vector3f();
        for (float[] line : FbWireframe.LINES) {
            direction.set(line[3] - line[0], line[4] - line[1], line[5] - line[2]).normalize();
            for (int end = 0; end < 6; end += 3) {
                buffer.addVertex(pose, line[end] / 16.0F, line[end + 1] / 16.0F, line[end + 2] / 16.0F)
                        .setColor(WIREFRAME_COLOR).setNormal(pose, direction).setLineWidth(lineWidth);
            }
        }
    }
}
