package org.thecelestialworkshop.celestisynth.util;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class EnchantmentUtil {
   private EnchantmentUtil() {
      throw new IllegalAccessError("Attempted to access a Utility Class!");
   }

   public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
      ItemEnchantments enchants = EnchantmentHelper.getEnchantmentsForCrafting(stack);

      for (Holder<Enchantment> holder : enchants.keySet()) {
         if (holder.is(key)) {
            return enchants.getLevel(holder);
         }
      }

      return 0;
   }
}
