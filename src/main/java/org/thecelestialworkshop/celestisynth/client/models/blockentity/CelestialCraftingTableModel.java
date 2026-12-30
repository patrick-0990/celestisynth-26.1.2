package org.thecelestialworkshop.celestisynth.client.models.blockentity;

import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class CelestialCraftingTableModel extends GeoModel<CelestialCraftingTableBlockEntity> {
   @Override
   public Identifier getAnimationResource(CelestialCraftingTableBlockEntity animatable) {
      return Celestisynth.prefix("celestial_crafting_table");
   }

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return Celestisynth.prefix("celestial_crafting_table");
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return Celestisynth.prefix("textures/block/celestial_crafting_table.png");
   }
}
