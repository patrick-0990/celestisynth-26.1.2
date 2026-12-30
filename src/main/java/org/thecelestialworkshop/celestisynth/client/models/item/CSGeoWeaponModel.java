package org.thecelestialworkshop.celestisynth.client.models.item;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.client.renderers.item.CSGeoWeaponRenderer;

/**
 * Model and texture depend on the rendered stack (Aquaflora blooming, Solaris soul dash, ...). The renderer
 * stores the names chosen by {@link CSGeoItem#model} and {@link CSGeoItem#texture} in the render state.
 */
public class CSGeoWeaponModel<T extends Item & CSGeoItem> extends GeoModel<T> {
   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("item/" + renderState.getOrDefaultGeckolibData(CSGeoWeaponRenderer.MODEL_NAME, "solaris"));
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/item/" + renderState.getOrDefaultGeckolibData(CSGeoWeaponRenderer.TEXTURE_NAME, "solaris") + ".png");
   }

   @Override
   public Identifier getAnimationResource(T animatable) {
      return Celestisynth.prefix("weapon");
   }
}
