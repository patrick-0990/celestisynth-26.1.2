package org.thecelestialworkshop.celestisynth.client.renderers.entity.mob;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.thecelestialworkshop.celestisynth.client.models.entity.mob.StarMonolithModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.StarMonolithRuneLayer;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StarMonolithRenderer extends GeoEntityRenderer<StarMonolith> {
   public StarMonolithRenderer(Context renderManager) {
      super(renderManager, new StarMonolithModel());
      this.addRenderLayer(new StarMonolithRuneLayer(this));
   }

   protected float getDeathMaxRotation(StarMonolith animatable) {
      return 0.0F;
   }

   public int getPackedOverlay(StarMonolith animatable, float u, float partialTick) {
      return OverlayTexture.NO_OVERLAY;
   }
}
