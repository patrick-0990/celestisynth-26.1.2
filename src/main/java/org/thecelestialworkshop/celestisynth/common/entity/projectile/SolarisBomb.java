package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SolarisBomb extends ThrowableProjectile implements CSWeaponUtil {
   private static final EntityDataAccessor<Integer> LOOSE_TARGET = SynchedEntityData.defineId(SolarisBomb.class, EntityDataSerializers.INT);

   public SolarisBomb(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public SolarisBomb(EntityType<? extends ThrowableProjectile> pEntityType, double pX, double pY, double pZ, Level pLevel) {
      super(pEntityType, pX, pY, pZ, pLevel);
   }

   public SolarisBomb(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
   }

   public void tick() {
      super.tick();
      if (this.getOwner() != null) {
         ParticleUtil.sendParticle(
            this.level(),
            ParticleTypes.FLAME,
            this.getX(),
            this.getY() + 0.5,
            this.getZ(),
            this.random.nextGaussian() * 0.05,
            this.random.nextGaussian() * 0.05,
            this.random.nextGaussian() * 0.05
         );
         if (this.getLooseTarget() == null) {
            double plX = this.getOwner().getX() - Mth.sin(this.tickCount / 8.0F) * 7.0F;
            double plY = this.getOwner().getY() + Mth.sin(this.tickCount / 4.0F) * 0.5;
            double plZ = this.getOwner().getZ() - Mth.cos(this.tickCount / 8.0F) * 7.0F;
            Vec3 plPos = new Vec3(plX, plY + 1.0, plZ);
            this.setDeltaMovement(plPos.subtract(this.position()).scale(0.1F));
         }

         List<Projectile> projectiles = this.level()
            .getEntitiesOfClass(Projectile.class, this.getBoundingBox())
            .stream()
            .filter(projectile -> projectile.getOwner() != this.getOwner())
            .toList();
         if (!projectiles.isEmpty()) {
            for (Projectile targets : projectiles) {
               targets.remove(RemovalReason.DISCARDED);
               this.explodeFire();
            }
         }
      } else {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   public static Stream<SolarisBomb> getAllBombsOwnedBy(LivingEntity owner, ServerLevel level) {
      return StreamSupport.stream(level.getAllEntities().spliterator(), false)
         .filter(mob -> mob instanceof SolarisBomb)
         .map(SolarisBomb.class::cast)
         .filter(bomb -> bomb.getOwner() == owner);
   }

   public static void handleHurtEvent(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.level() instanceof ServerLevel level
         && event.getSource().getEntity() instanceof LivingEntity owner
         && !event.getSource().is(DamageTypeTags.BYPASSES_COOLDOWN)) {
         List<SolarisBomb> candids = getAllBombsOwnedBy(owner, level).toList();
         if (!candids.isEmpty()) {
            SolarisBomb bomb = (SolarisBomb)candids.get(entity.getRandom().nextInt(candids.size()));
            bomb.setLooseTarget(entity);
            bomb.setDeltaMovement(entity.position().subtract(bomb.position()).scale(0.1));
         }
      }
   }

   public boolean hurtServer(ServerLevel hurtLevel, DamageSource pSource, float pAmount) {
      this.explodeFire();
      return super.hurtServer(hurtLevel, pSource, pAmount);
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (this.getOwner() instanceof Player player && pResult.getEntity() instanceof LivingEntity target && target != this.getOwner()) {
         this.initiateAbilityAttack(player, target, 5.0F, AttackHurtTypes.RAPID);
         target.igniteForSeconds(4.0F);
         if (target == this.getLooseTarget()) {
            this.explodeFire();
         }
      }
   }

   protected void onHitBlock(BlockHitResult pResult) {
      super.onHitBlock(pResult);
      this.explodeFire();
   }

   public void explodeFire() {
      this.playSound(SoundEvents.METAL_BREAK, 1.0F, 1.0F);

      for (int i = 0; i < 90; i++) {
         double xx = this.random.nextGaussian() * 0.05;
         double yy = this.random.nextGaussian() * 0.05;
         double zz = this.random.nextGaussian() * 0.05;
         ParticleUtil.sendParticle(this.level(), ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), xx, yy, zz);
         ParticleUtil.sendParticle(this.level(), ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), xx / 2.0, yy / 2.0, zz / 2.0);
      }

      for (LivingEntity targets : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.6, 1.6, 1.6))) {
         if (this.getOwner() instanceof Player player) {
            this.initiateAbilityAttack(player, targets, 2.0F, AttackHurtTypes.RAPID_NO_KB);
            targets.igniteForSeconds(2.0F);
         }
      }

      this.remove(RemovalReason.DISCARDED);
   }

   public boolean isNoGravity() {
      return true;
   }

   @Nullable
   public LivingEntity getLooseTarget() {
      int data = (Integer)this.entityData.get(LOOSE_TARGET);
      if (data == 0) {
         return null;
      } else {
         return this.level().getEntity((Integer)this.entityData.get(LOOSE_TARGET)) instanceof LivingEntity living ? living : null;
      }
   }

   public void setLooseTarget(LivingEntity target) {
      this.entityData.set(LOOSE_TARGET, target.getId());
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(LOOSE_TARGET, 0);
   }
}
