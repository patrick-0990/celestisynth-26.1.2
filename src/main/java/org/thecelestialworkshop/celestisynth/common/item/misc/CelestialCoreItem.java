package org.thecelestialworkshop.celestisynth.common.item.misc;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

public class CelestialCoreItem extends Item {
   public CelestialCoreItem(Properties pProperties) {
      super(pProperties);
   }

   @Override
   public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
      return new ItemStackTemplate(CSItems.CELESTIAL_CORE.get());
   }

   @Override
   public void inventoryTick(ItemStack pStack, ServerLevel pLevel, Entity pEntity, @Nullable EquipmentSlot slot) {
      super.inventoryTick(pStack, pLevel, pEntity, slot);
      if (this == CSItems.CELESTIAL_CORE_HEATED.get()) {
         if (pEntity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
         }

         pEntity.igniteForSeconds(3.0F);
      }
   }
}
