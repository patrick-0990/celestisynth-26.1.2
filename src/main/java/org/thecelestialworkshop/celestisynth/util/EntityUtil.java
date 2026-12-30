package org.thecelestialworkshop.celestisynth.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.material.Fluids;

public class EntityUtil {
   public static final SpawnPlacementType MONOLITH_SPAWNING_CONDITION = (levelReader, blockPos, entityType) -> SpawnPlacementTypes.ON_GROUND
         .isSpawnPositionOk(levelReader, blockPos, entityType)
      || levelReader.getFluidState(blockPos).is(Fluids.WATER);

   public static boolean isNotAPetOf(Entity owner, LivingEntity target) {
      return target instanceof OwnableEntity ownable && ownable.getOwner() == owner ? false : !target.isDeadOrDying() && !target.isRemoved();
   }

   private static <T extends LivingEntity & OwnableEntity> boolean isValidTargetForOwnableBase(T pet, LivingEntity potentialTarget) {
      if (potentialTarget == pet) {
         return false;
      }

      if (pet.getOwner() != null) {
         if (pet.getOwner() == potentialTarget) {
            return false;
         }

         if (potentialTarget instanceof OwnableEntity ownable && pet.getOwner() == ownable.getOwner()) {
            return false;
         }
      }

      return !potentialTarget.isDeadOrDying() && !potentialTarget.isRemoved();
   }

   public static <T extends LivingEntity & OwnableEntity> boolean isValidTargetForOwnable(T pet, LivingEntity potentialTarget) {
      return isValidTargetForOwnableBase(pet, potentialTarget)
         && pet.level() instanceof ServerLevel serverLevel
         && TargetingConditions.forCombat().test(serverLevel, pet, potentialTarget);
   }

   public static <T extends LivingEntity & OwnableEntity> TargetingConditions isValidTargetForOwnableCondition(T pet) {
      return TargetingConditions.forCombat().selector((target, level) -> isValidTargetForOwnableBase(pet, target));
   }
}
