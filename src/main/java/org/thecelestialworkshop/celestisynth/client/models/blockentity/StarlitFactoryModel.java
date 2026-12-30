package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class StarlitFactoryModel extends GeoModel<StarlitFactoryBlockEntity> {
   public ResourceLocation getAnimationResource(StarlitFactoryBlockEntity animatable) {
      return Celestisynth.prefix("animations/starlit_factory.animation.json");
   }

   public ResourceLocation getModelResource(StarlitFactoryBlockEntity animatable) {
      return Celestisynth.prefix("geo/starlit_factory.geo.json");
   }

   public ResourceLocation getTextureResource(StarlitFactoryBlockEntity entity) {
      return Celestisynth.prefix("textures/block/starlit_factory.png");
   }
}
