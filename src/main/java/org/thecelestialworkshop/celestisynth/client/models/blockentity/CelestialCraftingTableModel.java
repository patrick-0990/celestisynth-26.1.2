package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;
import com.geckolib.model.GeoModel;

public class CelestialCraftingTableModel extends GeoModel<CelestialCraftingTableBlockEntity> {
   public Identifier getAnimationResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("celestial_crafting_table");
   }

   public Identifier getModelResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("celestial_crafting_table");
   }

   public Identifier getTextureResource(CelestialCraftingTableBlockEntity entity) {
      return Celestisynth.prefix("textures/block/celestial_crafting_table.png");
   }
}
