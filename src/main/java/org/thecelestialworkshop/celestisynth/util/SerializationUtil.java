package org.thecelestialworkshop.celestisynth.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;

/**
 * Replacements for the NBT shortcuts removed in 1.21.5+ ({@code ItemStack#save}, {@code ItemStack#parseOptional}
 * and entity save data written straight to a {@link CompoundTag}). The item format is unchanged, so data saved
 * by 1.21.1 still loads.
 */
public final class SerializationUtil {
   private SerializationUtil() {
   }

   public static CompoundTag saveItemStack(HolderLookup.Provider registries, ItemStack stack) {
      Tag tag = ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
      return tag instanceof CompoundTag compound ? compound : new CompoundTag();
   }

   public static ItemStack loadItemStack(HolderLookup.Provider registries, CompoundTag tag) {
      return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
   }

   /** Entity data as it would be saved to disk, without the entity id. */
   public static CompoundTag saveEntity(Entity entity) {
      TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
      entity.saveWithoutId(output);
      return output.buildResult();
   }

   public static ValueInput input(HolderLookup.Provider registries, CompoundTag tag) {
      return TagValueInput.create(ProblemReporter.DISCARDING, registries, tag);
   }
}
