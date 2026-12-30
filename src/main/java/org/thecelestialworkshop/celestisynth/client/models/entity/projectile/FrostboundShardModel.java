package org.thecelestialworkshop.celestisynth.client.models.entity.projectile;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.thecelestialworkshop.celestisynth.Celestisynth;

// Entity models take a render state since 1.21.2; these static meshes need none, so they are Model<Unit>.
public class FrostboundShardModel extends Model<Unit> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Celestisynth.prefix("frostbound_shard_model"), "main");
   private final ModelPart shard;

   public FrostboundShardModel(ModelPart root) {
      super(root, RenderTypes::entityTranslucent);
      this.shard = root.getChild("shard");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition shard = partdefinition.addOrReplaceChild(
         "shard",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-3.0F, -5.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(0, 15)
            .addBox(-2.0F, -13.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition cube_r1 = shard.addOrReplaceChild(
         "cube_r1",
         CubeListBuilder.create().texOffs(0, 15).mirror().addBox(-1.0F, -10.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F)
      );
      PartDefinition cube_r2 = shard.addOrReplaceChild(
         "cube_r2",
         CubeListBuilder.create().texOffs(0, 15).addBox(-3.0F, -10.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F)
      );
      PartDefinition cube_r3 = shard.addOrReplaceChild(
         "cube_r3",
         CubeListBuilder.create().texOffs(0, 15).mirror().addBox(-1.0F, -10.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition cube_r4 = shard.addOrReplaceChild(
         "cube_r4",
         CubeListBuilder.create().texOffs(0, 15).addBox(-3.0F, -10.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      return LayerDefinition.create(meshdefinition, 32, 32);
   }
}
