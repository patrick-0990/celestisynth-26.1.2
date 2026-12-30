package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import software.bernie.geckolib.model.GeoModel;

public class StarMonolithModel extends GeoModel<StarMonolith> {
   public ResourceLocation getModelResource(StarMonolith animatable) {
      return Celestisynth.prefix("geo/mob/star_monolith.geo.json");
   }

   public ResourceLocation getTextureResource(StarMonolith animatable) {
      if (animatable.getVariant() == 2) {
         return Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_end.png");
      } else {
         return animatable.getVariant() == 1
            ? Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_nether.png")
            : Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_overworld.png");
      }
   }

   public ResourceLocation getAnimationResource(StarMonolith animatable) {
      return Celestisynth.prefix("animations/mob/star_monolith.animation.json");
   }
}
