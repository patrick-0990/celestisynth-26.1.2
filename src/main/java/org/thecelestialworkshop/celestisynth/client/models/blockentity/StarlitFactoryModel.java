package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class StarlitFactoryModel extends GeoModel<StarlitFactoryBlockEntity> {
   @Override
   public Identifier getAnimationResource(StarlitFactoryBlockEntity animatable) {
      return Celestisynth.prefix("starlit_factory");
   }

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("starlit_factory");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/block/starlit_factory.png");
   }
}
