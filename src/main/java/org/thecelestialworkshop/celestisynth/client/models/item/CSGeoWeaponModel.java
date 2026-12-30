package org.thecelestialworkshop.celestisynth.client.models.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class CSGeoWeaponModel<T extends Item & CSGeoItem> extends GeoModel<T> {
   public GeoItemRenderer<T> renderer;

   public Identifier getModelResource(T animatable) {
      return Celestisynth.prefix(
         "geo/item/" + (this.renderer != null ? animatable.model(this.renderer.getCurrentItemStack()) : animatable.geoIdentifier()) + ".geo.json"
      );
   }

   public Identifier getTextureResource(T animatable) {
      return Celestisynth.prefix(
         "textures/item/" + (this.renderer != null ? animatable.texture(this.renderer.getCurrentItemStack()) : animatable.geoIdentifier()) + ".png"
      );
   }

   public Identifier getAnimationResource(T animatable) {
      return Celestisynth.prefix("animations/weapon.animation.json");
   }
}
