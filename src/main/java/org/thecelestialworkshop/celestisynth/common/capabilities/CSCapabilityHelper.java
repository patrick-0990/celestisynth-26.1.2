package org.thecelestialworkshop.celestisynth.common.capabilities;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public interface CSCapabilityHelper {
   @Nullable
   default LivingEntity getLivingFromWorld(Level level, int id) {
      return level.getEntity(id) instanceof LivingEntity livingEntity ? livingEntity : null;
   }

   default boolean checkBoth(CompoundTag tag, byte tagByte, String id1, String id2) {
      return hasTagOfType(tag, id1, tagByte) && hasTagOfType(tag, id2, tagByte);
   }

   /** Replaces CompoundTag#contains(String, int), removed in 1.21.5. */
   static boolean hasTagOfType(CompoundTag tag, String key, byte tagByte) {
      Tag value = tag.get(key);
      return value != null && value.getId() == tagByte;
   }
}
