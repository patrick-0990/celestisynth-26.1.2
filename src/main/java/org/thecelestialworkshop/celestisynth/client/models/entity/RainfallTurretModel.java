package org.thecelestialworkshop.celestisynth.client.models.entity;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class RainfallTurretModel extends GeoModel<RainfallTurret> {
   public ResourceLocation getModelResource(RainfallTurret animatable) {
      return Celestisynth.prefix("geo/rainfall_turret.geo.json");
   }

   public ResourceLocation getTextureResource(RainfallTurret animatable) {
      return Celestisynth.prefix("textures/entity/rainfall_turret.png");
   }

   public ResourceLocation getAnimationResource(RainfallTurret animatable) {
      return Celestisynth.prefix("animations/rainfall_turret.animation.json");
   }

   public void setCustomAnimations(RainfallTurret animatable, long instanceId, AnimationState<RainfallTurret> animationState) {
      GeoBone head = this.getAnimationProcessor().getBone("head");
      GeoBone subhead = this.getAnimationProcessor().getBone("subhead");
      EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
      if (head != null) {
         head.setRotY((entityData.netHeadYaw() - 90.0F) * (float) (Math.PI / 180.0));
      }

      if (subhead != null) {
         subhead.setRotZ(animatable.getXSyncedRot() * (float) (Math.PI / 180.0));
      }
   }
}
