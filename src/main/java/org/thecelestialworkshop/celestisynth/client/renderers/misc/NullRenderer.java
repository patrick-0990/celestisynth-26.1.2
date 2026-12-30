package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public class NullRenderer<T extends Entity> extends EntityRenderer<T> {
   public NullRenderer(Context p_174008_) {
      super(p_174008_);
   }

   public ResourceLocation getTextureLocation(T p_114482_) {
      return Celestisynth.prefix("textures/entity/solaris_air");
   }
}
