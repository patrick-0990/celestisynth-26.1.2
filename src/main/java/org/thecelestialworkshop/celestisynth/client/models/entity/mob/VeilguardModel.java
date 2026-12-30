package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Veilguard;
import com.geckolib.animation.AnimationState;
import com.geckolib.model.GeoModel;

public class VeilguardModel extends GeoModel<Veilguard> {
   public Identifier getModelResource(Veilguard animatable) {
      return Celestisynth.prefix("geo/mob/veilguard.geo.json");
   }

   public Identifier getTextureResource(Veilguard animatable) {
      return Celestisynth.prefix("textures/entity/mob/veilguard.png");
   }

   public Identifier getAnimationResource(Veilguard animatable) {
      return Celestisynth.prefix("animations/mob/veilguard.animation.json");
   }

   public void setCustomAnimations(Veilguard animatable, long instanceId, AnimationState<Veilguard> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      if (animatable.hurtTime > 0) {
         this.getBone("body").ifPresent(part -> part.setRotZ(-Mth.cos(animatable.hurtTime * 0.1F) * 0.15F));
      }
   }
}
