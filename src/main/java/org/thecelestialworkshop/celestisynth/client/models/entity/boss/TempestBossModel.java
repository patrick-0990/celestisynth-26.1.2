package org.thecelestialworkshop.celestisynth.client.models.entity.boss;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class TempestBossModel extends GeoModel<TempestBoss> {
   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("tempest");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/entity/tempestboss/tempest.png");
   }

   @Override
   public Identifier getAnimationResource(TempestBoss animatable) {
      return Celestisynth.prefix("tempest");
   }
}
