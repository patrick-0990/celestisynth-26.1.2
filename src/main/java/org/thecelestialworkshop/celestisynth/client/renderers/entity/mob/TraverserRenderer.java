package org.thecelestialworkshop.celestisynth.client.renderers.entity.mob;

import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.thecelestialworkshop.celestisynth.client.models.entity.mob.TraverserModel;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;

public class TraverserRenderer extends GeoEntityRenderer<Traverser, LivingEntityRenderState> {
   public TraverserRenderer(Context renderManager) {
      super(renderManager, new TraverserModel());
   }
}
