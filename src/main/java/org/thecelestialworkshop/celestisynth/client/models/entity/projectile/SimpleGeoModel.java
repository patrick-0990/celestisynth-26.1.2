package org.thecelestialworkshop.celestisynth.client.models.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.GeoModel;

public class SimpleGeoModel<T extends GeoEntity> extends GeoModel<T> {
   public final String modelIdentifier;
   public final String modelExtension;

   public SimpleGeoModel(String modelIdentifier, String modelExtension) {
      this.modelIdentifier = modelIdentifier;
      this.modelExtension = modelExtension;
   }

   public SimpleGeoModel(String modelIdentifier) {
      this(modelIdentifier, "/");
   }

   public ResourceLocation getModelResource(T animatable) {
      return Celestisynth.prefix("geo/" + this.modelExtension + this.modelIdentifier + ".geo.json");
   }

   public ResourceLocation getTextureResource(T animatable) {
      return Celestisynth.prefix("textures/entity/" + this.modelExtension + this.modelIdentifier + ".png");
   }

   public ResourceLocation getAnimationResource(T animatable) {
      return Celestisynth.prefix("animations/" + this.modelIdentifier + ".animation.json");
   }
}
