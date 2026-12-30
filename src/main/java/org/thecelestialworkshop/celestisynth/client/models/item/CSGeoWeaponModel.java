package org.thecelestialworkshop.celestisynth.client.models.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class CSGeoWeaponModel<T extends Item & CSGeoItem> extends GeoModel<T> {
   public GeoItemRenderer<T> renderer;

   public ResourceLocation getModelResource(T animatable) {
      return Celestisynth.prefix(
         "geo/item/" + (this.renderer != null ? animatable.model(this.renderer.getCurrentItemStack()) : animatable.geoIdentifier()) + ".geo.json"
      );
   }

   public ResourceLocation getTextureResource(T animatable) {
      return Celestisynth.prefix(
         "textures/item/" + (this.renderer != null ? animatable.texture(this.renderer.getCurrentItemStack()) : animatable.geoIdentifier()) + ".png"
      );
   }

   public ResourceLocation getAnimationResource(T animatable) {
      return Celestisynth.prefix("animations/weapon.animation.json");
   }
}
