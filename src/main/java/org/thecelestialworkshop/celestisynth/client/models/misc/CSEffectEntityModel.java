package org.thecelestialworkshop.celestisynth.client.models.misc;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import com.geckolib.model.GeoModel;

public class CSEffectEntityModel extends GeoModel<CSEffectEntity> {
   public Identifier getModelResource(CSEffectEntity animatable) {
      return Celestisynth.prefix(animatable.getVisualType().getModel().getModelName());
   }

   public Identifier getTextureResource(CSEffectEntity animatable) {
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

   public Identifier getAnimationResource(CSEffectEntity animatable) {
      return Celestisynth.prefix("cs_effect");
   }
}
