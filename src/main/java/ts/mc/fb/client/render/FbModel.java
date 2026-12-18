package ts.mc.fb.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import ts.mc.fb.FloatingBase;

/**
 * The floating base model: a square deck with low walls, four seats and a single leg underneath.
 * Exported from models/FbModel.bbmodel (Blockbench); uses the 512x512 texture textures/entity/base/fb.png.
 */
public class FbModel extends EntityModel<FbRenderState> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "floatingbase"), "main");

    public FbModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(192, 16).addBox(-32.0F, -28.0F, -32.0F, 64.0F, 12.0F, 4.0F)
                        .texOffs(192, 0).addBox(-32.0F, -28.0F, 28.0F, 64.0F, 12.0F, 4.0F)
                        .texOffs(128, 136).addBox(28.0F, -28.0F, -28.0F, 4.0F, 12.0F, 56.0F)
                        .texOffs(0, 136).addBox(-32.0F, -28.0F, -28.0F, 4.0F, 12.0F, 56.0F)
                        .texOffs(0, 210).addBox(-13.0F, -28.0F, 32.0F, 26.0F, 13.0F, 13.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition deck = body.addOrReplaceChild("deck", CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-32.0F, -16.0F, -32.0F, 64.0F, 4.0F, 64.0F),
                PartPose.ZERO);

        deck.addOrReplaceChild("diag", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-32.0F, -15.0F, -32.0F, 64.0F, 3.0F, 64.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        body.addOrReplaceChild("seats", CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-8.0F, -18.0F, -24.0F, 16.0F, 2.0F, 16.0F)
                        .texOffs(0, 36).addBox(-24.0F, -18.0F, -8.0F, 16.0F, 2.0F, 16.0F)
                        .texOffs(0, 18).addBox(8.0F, -18.0F, -8.0F, 16.0F, 2.0F, 16.0F)
                        .texOffs(0, 0).addBox(-8.0F, -18.0F, 8.0F, 16.0F, 2.0F, 16.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("legs", CubeListBuilder.create()
                        .texOffs(0, 86).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 12.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
