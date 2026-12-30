package org.thecelestialworkshop.celestisynth.client.renderers.entity.mob;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.entity.mob.StarMonolithModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.StarMonolithRuneLayer;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;

public class StarMonolithRenderer extends GeoEntityRenderer<StarMonolith, LivingEntityRenderState> {
   public StarMonolithRenderer(Context renderManager) {
      super(renderManager, new StarMonolithModel());
      this.withRenderLayer(new StarMonolithRuneLayer(this));
   }

   @Override
   protected float getDeathMaxRotation(GeoRenderState renderState) {
      return 0.0F;
   }

   @Override
   public int getPackedOverlay(StarMonolith animatable, @Nullable Void relatedObject, float u, float partialTick) {
      return OverlayTexture.NO_OVERLAY;
   }

   // The monolith is taller than its hitbox (1.21.1 set noCulling on the entity type).
   @Override
   protected boolean affectedByCulling(StarMonolith entity) {
      return false;
   }
}
