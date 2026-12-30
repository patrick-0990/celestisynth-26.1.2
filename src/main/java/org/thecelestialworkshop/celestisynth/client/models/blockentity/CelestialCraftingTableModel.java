package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class CelestialCraftingTableModel extends GeoModel<CelestialCraftingTableBlockEntity> {
   public ResourceLocation getAnimationResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("animations/celestial_crafting_table.animation.json");
   }

   public ResourceLocation getModelResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("geo/celestial_crafting_table.geo.json");
   }

   public ResourceLocation getTextureResource(CelestialCraftingTableBlockEntity entity) {
      return Celestisynth.prefix("textures/block/celestial_crafting_table.png");
   }
}
