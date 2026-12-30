package org.thecelestialworkshop.celestisynth.client.models.misc;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import software.bernie.geckolib.model.GeoModel;

public class CSEffectEntityModel extends GeoModel<CSEffectEntity> {
   public ResourceLocation getModelResource(CSEffectEntity animatable) {
      return Celestisynth.prefix("geo/" + animatable.getVisualType().getModel().getModelName() + ".geo.json");
   }

   public ResourceLocation getTextureResource(CSEffectEntity animatable) {
      return animatable.getVisualType().getFrames() > 0
         ? Celestisynth.prefix(
            "textures/entity/visuals/"
               + animatable.getVisualType().getTexture()
               + "/"
               + animatable.getVisualType().getTexture()
               + animatable.getFrameLevel()
               + ".png"
         )
         : Celestisynth.prefix("textures/entity/visuals/" + animatable.getVisualType().getTexture() + ".png");
   }

   public ResourceLocation getAnimationResource(CSEffectEntity animatable) {
      return Celestisynth.prefix("animations/cs_effect.animation.json");
   }
}
