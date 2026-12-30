package org.thecelestialworkshop.celestisynth.client.models.entity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class RainfallTurretModel extends GeoModel<RainfallTurret> {
   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("rainfall_turret");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/entity/rainfall_turret.png");
   }

   @Override
   public Identifier getAnimationResource(RainfallTurret animatable) {
      return Celestisynth.prefix("rainfall_turret");
   }
}
