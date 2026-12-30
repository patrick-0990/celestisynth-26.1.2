package org.thecelestialworkshop.celestisynth.client.models.entity.boss;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;
import com.geckolib.model.GeoModel;

public class TempestBossModel extends GeoModel<TempestBoss> {
   public Identifier getModelResource(TempestBoss animatable) {
      return Celestisynth.prefix("geo/tempest.geo.json");
   }

   public Identifier getTextureResource(TempestBoss animatable) {
      return Celestisynth.prefix("textures/entity/tempestboss/tempest.png");
   }

   public Identifier getAnimationResource(TempestBoss animatable) {
      return Celestisynth.prefix("animations/tempest.animation.json");
   }
}
