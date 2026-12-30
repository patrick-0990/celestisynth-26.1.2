package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;
import com.geckolib.model.GeoModel;

public class CelestialCraftingTableModel extends GeoModel<CelestialCraftingTableBlockEntity> {
   public Identifier getAnimationResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("animations/celestial_crafting_table.animation.json");
   }

   public Identifier getModelResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("geo/celestial_crafting_table.geo.json");
   }

   public Identifier getTextureResource(CelestialCraftingTableBlockEntity entity) {
      return Celestisynth.prefix("textures/block/celestial_crafting_table.png");
   }
}
