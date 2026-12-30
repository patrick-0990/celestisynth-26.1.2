package org.thecelestialworkshop.celestisynth.common.capabilities;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public interface CSCapabilityHelper {
   @Nullable
   default LivingEntity getLivingFromWorld(Level level, int id) {
      return level.getEntity(id) instanceof LivingEntity livingEntity ? livingEntity : null;
   }

   default boolean checkBoth(CompoundTag tag, byte tagByte, String id1, String id2) {
      return tag.contains(id1, tagByte) && tag.contains(id2, tagByte);
   }
}
