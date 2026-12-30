package org.thecelestialworkshop.celestisynth.client.models.entity.projectile;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.model.GeoModel;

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

   public Identifier getModelResource(T animatable) {
      return Celestisynth.prefix(this.modelExtension + this.modelIdentifier);
   }

   public Identifier getTextureResource(T animatable) {
      return Celestisynth.prefix("textures/entity/" + this.modelExtension + this.modelIdentifier + ".png");
   }

   public Identifier getAnimationResource(T animatable) {
      return Celestisynth.prefix(this.modelIdentifier);
   }
}
