package org.thecelestialworkshop.celestisynth.client.models.entity.boss;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;
import software.bernie.geckolib.model.GeoModel;

public class TempestBossModel extends GeoModel<TempestBoss> {
   public ResourceLocation getModelResource(TempestBoss animatable) {
      return Celestisynth.prefix("geo/tempest.geo.json");
   }

   public ResourceLocation getTextureResource(TempestBoss animatable) {
      return Celestisynth.prefix("textures/entity/tempestboss/tempest.png");
   }

   public ResourceLocation getAnimationResource(TempestBoss animatable) {
      return Celestisynth.prefix("animations/tempest.animation.json");
   }
}
