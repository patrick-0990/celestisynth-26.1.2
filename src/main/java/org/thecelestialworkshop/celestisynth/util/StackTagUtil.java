package org.thecelestialworkshop.celestisynth.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

/**
 * Access to the mutable {@link DataComponents#CUSTOM_DATA} tag of a stack.
 *
 * <p>Weapons keep transient state (animation timers, attack index...) here and edit it in place, as the
 * original mod did through {@code CustomData#getUnsafe()}. That method no longer exists, so the backing
 * {@code tag} field is opened by the access transformer.
 */
public final class StackTagUtil {
   private StackTagUtil() {
      throw new IllegalAccessError("Attempted to access a Utility Class!");
   }

   public static CompoundTag root(ItemStack stack) {
      CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
      if (custom != null) {
         return custom.tag;
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()));
      return rootOrNull(stack);
   }

   @Nullable
   public static CompoundTag rootOrNull(ItemStack stack) {
      CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
      return custom == null ? null : custom.tag;
   }

   public static CompoundTag element(ItemStack stack, String key) {
      CompoundTag root = root(stack);
      if (!(root.get(key) instanceof CompoundTag)) {
         root.put(key, new CompoundTag());
      }

      return root.getCompoundOrEmpty(key);
   }

   @Nullable
   public static CompoundTag elementOrNull(ItemStack stack, String key) {
      CompoundTag root = rootOrNull(stack);
      return root != null && root.get(key) instanceof CompoundTag tag ? tag : null;
   }
}
