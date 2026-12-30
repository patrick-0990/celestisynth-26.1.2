package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;
import com.geckolib.model.GeoModel;

public class StarlitFactoryModel extends GeoModel<StarlitFactoryBlockEntity> {
   public Identifier getAnimationResource(StarlitFactoryBlockEntity animatable) {
      return Celestisynth.prefix("animations/starlit_factory.animation.json");
   }

   public Identifier getModelResource(StarlitFactoryBlockEntity animatable) {
      return Celestisynth.prefix("geo/starlit_factory.geo.json");
   }

   public Identifier getTextureResource(StarlitFactoryBlockEntity entity) {
      return Celestisynth.prefix("textures/block/starlit_factory.png");
   }
}
