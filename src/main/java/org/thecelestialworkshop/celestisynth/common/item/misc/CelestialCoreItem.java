package org.thecelestialworkshop.celestisynth.common.item.misc;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

public class CelestialCoreItem extends Item {
   public CelestialCoreItem(Properties pProperties) {
      super(pProperties);
   }

   public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
      return new ItemStack((ItemLike)CSItems.CELESTIAL_CORE.get());
   }

   public boolean hasCraftingRemainingItem(ItemStack stack) {
      return true;
   }

   public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
      super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
      if (this == CSItems.CELESTIAL_CORE_HEATED.get()) {
         if (pEntity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
         }

         pEntity.igniteForSeconds(3.0F);
      }
   }
}
