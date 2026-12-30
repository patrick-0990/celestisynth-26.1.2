package org.thecelestialworkshop.celestisynth.client.models.entity.mob;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import com.geckolib.model.GeoModel;

public class TraverserModel extends GeoModel<Traverser> {
   public Identifier getModelResource(Traverser animatable) {
      return Celestisynth.prefix("mob/traverser");
   }

   public Identifier getTextureResource(Traverser animatable) {
      return Celestisynth.prefix("textures/entity/mob/traverser.png");
   }

   public Identifier getAnimationResource(Traverser animatable) {
      return Celestisynth.prefix("mob/traverser");
   }
}
