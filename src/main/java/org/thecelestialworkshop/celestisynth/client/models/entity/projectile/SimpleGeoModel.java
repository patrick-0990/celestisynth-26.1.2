package org.thecelestialworkshop.celestisynth.client.models.entity.projectile;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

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

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix(this.modelExtension + this.modelIdentifier);
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/entity/" + this.modelExtension + this.modelIdentifier + ".png");
   }

   @Override
   public Identifier getAnimationResource(T animatable) {
      return Celestisynth.prefix(this.modelIdentifier);
   }
}
