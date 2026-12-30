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
public class RainfallLaserModel extends Model<Unit> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Celestisynth.prefix("rainfall_arrow_model"), "main");
   private final ModelPart bone;

   public RainfallLaserModel(ModelPart root) {
      super(root, RenderTypes::entityTranslucent);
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
}
