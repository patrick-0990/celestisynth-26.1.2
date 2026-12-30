package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Veilguard;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class VeilguardModel extends GeoModel<Veilguard> {
   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("mob/veilguard");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/entity/mob/veilguard.png");
   }

   @Override
   public Identifier getAnimationResource(Veilguard animatable) {
      return Celestisynth.prefix("mob/veilguard");
   }
}
