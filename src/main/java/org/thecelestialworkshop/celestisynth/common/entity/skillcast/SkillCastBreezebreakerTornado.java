package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class SkillCastBreezebreakerTornado extends EffectControllerEntity {
   public SkillCastBreezebreakerTornado(EntityType<?> entityType, Level level) {
      super(entityType, level);
   }

   @Override
   public void tick() {
      super.tick();
      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      this.setAngleX(this.getAngleX() + this.getAddAngleX());
      this.setAngleY(this.getAngleY() + this.getAddAngleY());
      this.setAngleZ(this.getAngleZ() + this.getAddAngleZ());
      double newX = this.getX() + this.getAngleX();
      double newY = this.getY() + this.getAngleY();
      double newZ = this.getZ() + this.getAngleZ();
      BlockPos newPos = new BlockPos((int)newX, (int)newY, (int)newZ);
      double range = 6.0;

      for (Entity entityBatch : this.level()
         .getEntitiesOfClass(Entity.class, new AABB(newX + range, newY + range * 2.0, newZ + range, newX - range, newY - range, newZ - range))) {
         if (entityBatch instanceof LivingEntity target && target != ownerPlayer && target.isAlive()) {
            this.initiateAbilityAttack(ownerPlayer, target, this.damage, AttackHurtTypes.RAPID_NO_KB);
            target.setDeltaMovement(0.0, 0.05, 0.0);
         }

         if (entityBatch instanceof Projectile projectile) {
            projectile.remove(RemovalReason.DISCARDED);
         }
      }

      for (int yLevel = -1; yLevel < 6; yLevel++) {
         if (yLevel == -1 || yLevel == 0 || yLevel == 1) {
            CSEffectEntity.createInstance(
               ownerPlayer, this, (CSVisualType)CSVisualTypes.SOLARIS_AIR_FLAT.get(), this.getAngleX(), this.getAngleY() + yLevel, this.getAngleZ()
            );
         }

         if (yLevel == 2 || yLevel == 3) {
            CSEffectEntity.createInstance(
               ownerPlayer, this, (CSVisualType)CSVisualTypes.SOLARIS_AIR_MEDIUM_FLAT.get(), this.getAngleX(), this.getAngleY() + yLevel, this.getAngleZ()
            );
         }

         if (yLevel == 4 || yLevel == 5) {
            CSEffectEntity.createInstance(
               ownerPlayer, this, (CSVisualType)CSVisualTypes.SOLARIS_AIR_LARGE_FLAT.get(), this.getAngleX(), this.getAngleY() + yLevel, this.getAngleZ()
            );
         }
      }

      if (this.tickCount % 20 == 0) {
         this.level()
            .playSound(
               this.level().getPlayerByUUID(this.getOwnerUUID()),
               this.getAngleX(),
               this.getAngleY(),
               this.getAngleZ(),
               (SoundEvent)CSSoundEvents.WHIRLWIND.get(),
               SoundSource.HOSTILE,
               0.1F,
               0.5F + this.random.nextFloat()
            );
      }

      int radius = 2;

      for (int sx = -radius; sx <= radius; sx++) {
         for (int sy = -radius; sy <= radius; sy++) {
            for (int sz = -radius; sz <= radius; sz++) {
               if (this.level().getBlockState(newPos.offset(sx, sy, sz)).canBeReplaced()) {
                  this.level().destroyBlock(newPos.offset(sx, sy, sz), false, ownerPlayer);
               }
            }
         }
      }

      if (this.tickCount == 100 || !this.level().getBlockState(newPos).isAir()) {
         this.remove(RemovalReason.DISCARDED);
      }
   }
}
