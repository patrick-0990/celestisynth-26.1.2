package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/** Renders nothing: used by entities that only control effects (skill casts, cameras). */
public class NullRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
   public NullRenderer(Context context) {
      super(context);
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}
