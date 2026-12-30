package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class KeresSlash extends ThrowableProjectile implements GeoEntity, CSWeaponUtil {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public float baseDamage = 2.0F;
   private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(KeresSlash.class, EntityDataSerializers.FLOAT);

   public KeresSlash(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public KeresSlash(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
   }

   public void tick() {
      super.tick();
      if (this.tickCount > 40) {
         this.remove(RemovalReason.DISCARDED);
      }

      Vec3 particleDir = this.getDeltaMovement().normalize().reverse().scale(0.2);
      ParticleUtil.sendParticle(this.level(), (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(), this.position().add(0.0, 1.25, 0.0), particleDir);
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (this.getOwner() instanceof LivingEntity owner && pResult.getEntity() instanceof LivingEntity target && target != owner) {
         target.addEffect(new MobEffectInstance(CSMobEffects.CURSEBANE, 100, 1));
         float damageCalculation = this.baseDamage + target.getMaxHealth() * (this.baseDamage * 0.0035F);
         this.initiateAbilityAttack(owner, target, damageCalculation, this.damageSources().indirectMagic(this, this.getOwner()), AttackHurtTypes.RAPID_NO_KB);
         owner.heal(damageCalculation * 0.5F);

         for (int i = 0; i < 15; i++) {
            Vec3 attackParticle = this.getDeltaMovement()
               .normalize()
               .xRot((float)this.random.nextGaussian() * 0.1F)
               .yRot((float)this.random.nextGaussian() * 0.1F)
               .zRot((float)this.random.nextGaussian() * 0.1F);
            ParticleUtil.sendParticle(this.level(), ParticleTypes.POOF, this.position().add(0.0, 1.25, 0.0), attackParticle);
         }
      }
   }

   protected void onHitBlock(BlockHitResult pResult) {
      super.onHitBlock(pResult);
      this.remove(RemovalReason.DISCARDED);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.keres_slash.idle"))));
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean isInWater() {
      return false;
   }

   public boolean isNoGravity() {
      return true;
   }

   public float getRoll() {
      return (Float)this.entityData.get(ROLL);
   }

   public void setRoll(float roll) {
      this.entityData.set(ROLL, roll);
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(ROLL, 0.0F);
   }
}
