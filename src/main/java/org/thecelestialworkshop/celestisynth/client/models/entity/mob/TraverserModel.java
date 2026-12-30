package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import software.bernie.geckolib.model.GeoModel;

public class TraverserModel extends GeoModel<Traverser> {
   public ResourceLocation getModelResource(Traverser animatable) {
      return Celestisynth.prefix("geo/mob/traverser.geo.json");
   }

   public ResourceLocation getTextureResource(Traverser animatable) {
      return Celestisynth.prefix("textures/entity/mob/traverser.png");
   }

   public ResourceLocation getAnimationResource(Traverser animatable) {
      return Celestisynth.prefix("animations/mob/traverser.animation.json");
   }
}
