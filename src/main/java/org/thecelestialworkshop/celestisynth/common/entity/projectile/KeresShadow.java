package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageSources;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.EntityUtil;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class KeresShadow extends ThrowableProjectile implements CSWeaponUtil {
   private static final EntityDataAccessor<Integer> HOMING_TARGET = SynchedEntityData.defineId(KeresShadow.class, EntityDataSerializers.INT);
   public float damage;

   public KeresShadow(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public KeresShadow(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
   }

   public void tick() {
      super.tick();
      double xx = this.random.nextGaussian() * 0.02;
      double yy = this.random.nextGaussian() * 0.02;
      double zz = this.random.nextGaussian() * 0.02;
      Vec3 offsetVector = this.getDeltaMovement().normalize().scale(4.0);
      ParticleUtil.sendParticle(
         this.level(),
         (SimpleParticleType)CSParticleTypes.KERES_ASH.get(),
         this.getX() + offsetVector.x(),
         this.getY() + offsetVector.y() + 1.0,
         this.getZ() + offsetVector.z(),
         xx,
         yy,
         zz
      );
      if (this.getHomingTarget() != null) {
         Vec3 positionAmends = this.getHomingTarget().position().subtract(this.position());
         double posAmendScale = 0.05;
         this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(positionAmends.normalize().scale(posAmendScale)));
         if (this.getBoundingBox().inflate(1.0).intersects(this.getHomingTarget().getBoundingBox())) {
            this.onHitEntity(new EntityHitResult(this.getHomingTarget()));
         }
      } else if (this.level() instanceof ServerLevel serverLevel) {
         // TargetingConditions need a ServerLevel since 1.21.2; the client follows the synced homing target.
         TargetingConditions selectFreshTarget = TargetingConditions.forCombat()
            .range(128.0)
            .ignoreLineOfSight()
            .selector((living, level) -> living != this.getOwner() && EntityUtil.isNotAPetOf(this.getOwner(), living));
         List<LivingEntity> targetList = this.level()
            .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(32.0), entity -> selectFreshTarget.test(serverLevel, null, entity));
         if (!targetList.isEmpty()) {
            this.setHomingTarget((LivingEntity)targetList.get(this.random.nextInt(targetList.size())));
         } else if (this.getOwner() instanceof LivingEntity owner) {
            if (this.tickCount >= 20) {
               this.setHomingTarget(owner);
            }
         } else {
            this.remove(RemovalReason.DISCARDED);
         }
      }
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (pResult.getEntity() instanceof LivingEntity target && this.getOwner() instanceof LivingEntity owner) {
         if (target == owner) {
            owner.heal(1.0F);
            if (owner instanceof Player player) {
               player.getFoodData().eat(2, 0.0F);
            }

            owner.playSound(SoundEvents.AMETHYST_BLOCK_BREAK);
         } else {
            target.hurt(CSDamageSources.instance(this.level()).rapidPlayerAttack(owner), this.damage);
            target.playSound(SoundEvents.WITHER_BREAK_BLOCK, 0.2F, 1.0F + this.random.nextFloat() * 0.5F);
            KeresSlash slash = new KeresSlash((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_SLASH.get(), owner, this.level());
            double d0 = target.getX() - owner.getX();
            double d1 = target.getY() - owner.getY();
            double d2 = target.getZ() - owner.getZ();
            slash.setRoll((float)(this.random.nextGaussian() * 360.0));
            slash.snapTo(owner.position());
            slash.baseDamage = this.damage / 2.0F;
            slash.shoot(d0, d1, d2, 2.0F, 0.0F);
            this.level().addFreshEntity(slash);
            this.level()
               .playSound(
                  null,
                  owner.blockPosition(),
                  (SoundEvent)CSSoundEvents.SLASH_WATER.get(),
                  SoundSource.PLAYERS,
                  0.02F,
                  (float)(1.5 + this.level().getRandom().nextDouble() * 0.5)
               );
         }

         if (target == this.getHomingTarget()) {
            this.remove(RemovalReason.DISCARDED);
         }
      }
   }

   public boolean isNoGravity() {
      return true;
   }

   protected void addAdditionalSaveData(ValueOutput pCompound) {
      super.addAdditionalSaveData(pCompound);
      this.remove(RemovalReason.DISCARDED);
   }

   protected void readAdditionalSaveData(ValueInput pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.remove(RemovalReason.DISCARDED);
   }

   @Nullable
   public LivingEntity getHomingTarget() {
      int data = (Integer)this.entityData.get(HOMING_TARGET);
      if (data == 0) {
         return null;
      } else {
         return this.level().getEntity((Integer)this.entityData.get(HOMING_TARGET)) instanceof LivingEntity living ? living : null;
      }
   }

   public void setHomingTarget(LivingEntity target) {
      this.entityData.set(HOMING_TARGET, target.getId());
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(HOMING_TARGET, 0);
   }
}
