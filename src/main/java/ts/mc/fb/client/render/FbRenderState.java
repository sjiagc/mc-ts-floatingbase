package ts.mc.fb.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class FbRenderState extends EntityRenderState {
    public float yRot;
    // Draw the wireframe instead of the model: immersive view is on and the local player is on this base.
    public boolean wireframe;
}
