package org.thecelestialworkshop.celestisynth.client.models.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public class RainfallLaserModel<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Celestisynth.prefix("rainfall_arrow_model"), "main");
   private final ModelPart bone;

   public RainfallLaserModel(ModelPart root) {
      this.bone = root.getChild("bone");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition bone = partdefinition.addOrReplaceChild(
         "bone",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 16.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(2, 2)
            .addBox(-3.0F, -24.0F, -3.0F, 6.0F, 16.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(4, 4)
            .addBox(-2.0F, -42.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(4, 4)
            .addBox(-2.0F, 24.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(2, 2)
            .addBox(-3.0F, 8.0F, -3.0F, 6.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 32, 32);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int colour) {
      this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, colour);
   }
}
