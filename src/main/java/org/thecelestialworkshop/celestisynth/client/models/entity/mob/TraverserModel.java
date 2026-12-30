package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class TraverserModel extends GeoModel<Traverser> {
   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("mob/traverser");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/entity/mob/traverser.png");
   }

   @Override
   public Identifier getAnimationResource(Traverser animatable) {
      return Celestisynth.prefix("mob/traverser");
   }
}
