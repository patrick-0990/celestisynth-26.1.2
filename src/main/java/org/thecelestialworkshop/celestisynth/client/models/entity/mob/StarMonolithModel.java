package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;

public class StarMonolithModel extends GeoModel<StarMonolith> {
   // The texture depends on the dimension variant; GeckoLib 5 resolves textures from the render state.
   private static final DataTicket<Integer> VARIANT = DataTicket.create("celestisynth:star_monolith_variant", Integer.class);

   @Override
   public void addAdditionalStateData(StarMonolith animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
      renderState.addGeckolibData(VARIANT, animatable.getVariant());
   }

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("mob/star_monolith");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      int variant = renderState.getOrDefaultGeckolibData(VARIANT, 0);
      if (variant == 2) {
         return Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_end.png");
      } else {
         return variant == 1
            ? Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_nether.png")
            : Celestisynth.prefix("textures/entity/mob/star_monolith/star_monolith_overworld.png");
      }
   }

   @Override
   public Identifier getAnimationResource(StarMonolith animatable) {
      return Celestisynth.prefix("mob/star_monolith");
   }
}
