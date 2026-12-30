package org.thecelestialworkshop.celestisynth.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class StackTagUtil {
   private StackTagUtil() {
      throw new IllegalAccessError("Attempted to access a Utility Class!");
   }

   public static CompoundTag root(ItemStack stack) {
      CustomData custom = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      if (custom != null) {
         return custom.getUnsafe();
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()));
      return rootOrNull(stack);
   }

   @Nullable
   public static CompoundTag rootOrNull(ItemStack stack) {
      CustomData custom = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return custom == null ? null : custom.getUnsafe();
   }

   public static CompoundTag element(ItemStack stack, String key) {
      CompoundTag root = root(stack);
      if (!root.contains(key, 10)) {
         root.put(key, new CompoundTag());
      }

      return root.getCompound(key);
   }

   @Nullable
   public static CompoundTag elementOrNull(ItemStack stack, String key) {
      CompoundTag root = rootOrNull(stack);
      return root != null && root.contains(key, 10) ? root.getCompound(key) : null;
   }
}
