package org.thecelestialworkshop.celestisynth.client.models.entity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import com.geckolib.animation.AnimationState;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.model.data.EntityModelData;

public class RainfallTurretModel extends GeoModel<RainfallTurret> {
   public Identifier getModelResource(RainfallTurret animatable) {
      return Celestisynth.prefix("geo/rainfall_turret.geo.json");
   }

   public Identifier getTextureResource(RainfallTurret animatable) {
      return Celestisynth.prefix("textures/entity/rainfall_turret.png");
   }

   public Identifier getAnimationResource(RainfallTurret animatable) {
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
