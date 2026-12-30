package org.thecelestialworkshop.celestisynth.common.entity.mob.natural;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;
import org.thecelestialworkshop.celestisynth.common.entity.goals.ActionStoppableMoveToTargetGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.AnimatedMultiTriggerGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.AnimatedTriggerGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.AnimatedMultiTriggerGoal.Triggerable;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class Veilguard extends Monster implements GeoEntity, FixedMovesetEntity, CSWeaponUtil {
   private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Veilguard.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(Veilguard.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static final int ACTION_MELEE = 1;
   public static final int ACTION_SMASH = 2;
   public static final int ACTION_RAGE = 3;
   public int nextAttack = 1;

   public Veilguard(EntityType<? extends Monster> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 200.0)
         .add(Attributes.FOLLOW_RANGE, 128.0)
         .add(Attributes.MOVEMENT_SPEED, 0.18F)
         .add(Attributes.ATTACK_DAMAGE, 13.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
         .add(Attributes.ARMOR, 20.0);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector
         .addGoal(1, new AnimatedTriggerGoal(this, 1, 60.0, 50.0, this.getBbWidth() + 3.0F, mob -> this.nextAttack == 1, () -> this.drillPunch(false)));
      this.goalSelector
         .addGoal(1, new AnimatedTriggerGoal(this, 2, 50.0, 25.0, this.getBbWidth() + 4.0F, mob -> this.nextAttack == 2, () -> this.smash(false)));
      this.goalSelector
         .addGoal(
            1,
            new AnimatedMultiTriggerGoal(
               this,
               3,
               60.0,
               this.getBbWidth() + 4.0F,
               mob -> this.nextAttack == 3,
               new Triggerable(20, () -> this.drillPunch(true)),
               new Triggerable(25, () -> this.drillPunch(true)),
               new Triggerable(40, () -> this.smash(true))
            )
         );
      this.goalSelector.addGoal(2, new ActionStoppableMoveToTargetGoal(this, 1.0, true, this.getBbWidth() + 2.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[]{Veilguard.class}));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, false, (entity, level) -> !(entity instanceof Veilguard)));
   }

   public void loopAttack() {
      this.nextAttack = 1 + this.random.nextInt(3);
   }

   public void tick() {
      super.tick();
      if (this.getAction() == 1 && this.getAnimationTick() > 0 && this.getAnimationTick() < 45) {
         this.playSound((SoundEvent)CSSoundEvents.HEARTBEAT.get(), 0.15F, 1.5F);

         for (LivingEntity target : this.level()
            .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0))
            .stream()
            .filter(e -> e != this)
            .toList()) {
            if (!(target instanceof Player player && player.isCreative())) {
               target.setDeltaMovement(target.getDeltaMovement().add(this.position().subtract(target.position()).normalize().scale(0.05)));
            }
         }
      }
   }

   public void smash(boolean isRage) {
      AABB aabb = new AABB(this.position().subtract(4.0, 2.0, 4.0), this.position().add(4.0, 2.0, 4.0))
         .move(0.0, 2.0, 0.0)
         .move(this.getLookAngle().scale(3.5));
      List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, aabb).stream().filter(e -> e != this).toList();
      this.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get(), 0.3F, 0.5F);
      this.playSound((SoundEvent)CSSoundEvents.BASS_PULSE.get(), 0.3F, 1.5F);
      this.playSound((SoundEvent)CSSoundEvents.GROUND_IMPACT_WATER.get(), 0.3F, 1.0F);

      for (int i = 0; i < 45; i++) {
         for (int j = 0; j < 5; j++) {
            Vec3 vec = this.getLookAngle().scale(3.5);
            ParticleUtil.sendParticle(
               this.level(),
               (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
               this.position().add(0.0, 0.25, 0.0).add(vec.x(), 0.0, vec.z()).add(Mth.sin(i) * j, 0.0, Mth.cos(i) * j),
               Vec3.ZERO.add(Mth.sin(i) * 0.05, 0.05, Mth.cos(i) * 0.05)
            );
            ParticleUtil.sendParticle(
               this.level(),
               ParticleTypes.POOF,
               this.position().add(0.0, 0.25, 0.0).add(vec.x(), 0.0, vec.z()).add(Mth.sin(i) * j, 0.0, Mth.cos(i) * j),
               Vec3.ZERO.add(Mth.sin(i) * 0.05, 0.05, Mth.cos(i) * 0.05)
            );
         }
      }

      for (LivingEntity target : targets) {
         if (this.level() instanceof ServerLevel hurtLevel && this.doHurtTarget(hurtLevel, target)) {
            target.setDeltaMovement(this.position().subtract(target.position()).normalize().scale(-3.0));
         }
      }

      if (isRage) {
         this.setDeltaMovement(this.getLookAngle().normalize().scale(-3.5).subtract(0.0, 3.0, 0.0));
      }

      this.loopAttack();
   }

   public void drillPunch(boolean isRage) {
      AABB aabb = new AABB(this.position().subtract(2.0, 2.0, 2.0), this.position().add(2.0, 2.0, 2.0))
         .move(0.0, 2.0, 0.0)
         .move(this.getLookAngle().scale(3.5));
      List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, aabb).stream().filter(e -> e != this).toList();
      this.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get(), 0.3F, 0.5F);
      if (!targets.isEmpty()) {
         this.playSound((SoundEvent)CSSoundEvents.BASS_PULSE.get(), 0.3F, 1.5F);

         for (int i = 0; i < 90; i++) {
            ParticleUtil.sendParticle(
               this.level(),
               (SimpleParticleType)CSParticleTypes.RAINFALL_BEAM.get(),
               this.position().add(0.0, 2.0, 0.0).add(this.getLookAngle().scale(3.5)),
               Vec3.ZERO.add(this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2)
            );
         }
      }

      for (LivingEntity target : targets) {
         if (this.level() instanceof ServerLevel hurtLevel && this.doHurtTarget(hurtLevel, target)) {
            if (isRage) {
               target.setDeltaMovement(this.position().subtract(target.position()).normalize().scale(-1.5));
               target.invulnerableTime = 0;
            } else {
               target.setDeltaMovement(this.position().subtract(target.position()).normalize().scale(-3.0));
            }
         }
      }

      if (isRage) {
         this.setDeltaMovement(this.getLookAngle().normalize().scale(1.25));
      } else {
         this.loopAttack();
      }
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean doHurtTarget(ServerLevel hurtLevel, Entity pEntity) {
      float f = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      DamageSource source = this.damageSources().mobAttack(this);
      if (pEntity instanceof LivingEntity living && this.getAction() == 1) {
         f += living.getHealth() * 0.2F;
      }

      if (this.level() instanceof ServerLevel server) {
         f = EnchantmentHelper.modifyDamage(server, this.getWeaponItem(), pEntity, source, f);
      }

      boolean flag = pEntity.hurtServer(hurtLevel, source, f);
      if (flag) {
         if (this.level() instanceof ServerLevel server) {
            EnchantmentHelper.doPostAttackEffects(server, pEntity, source);
         }

         this.setLastHurtMob(pEntity);
      }

      return flag;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(
         new AnimationController<>("base_controller", 5,
            state -> {
               if (this.getAction() == 3) {
                  return state.setAndContinue(RawAnimation.begin().thenLoop("animation.veilguard.rage"));
               } else if (this.getAction() == 2) {
                  return state.setAndContinue(RawAnimation.begin().thenLoop("animation.veilguard.smash"));
               } else if (this.getAction() == 1) {
                  return state.setAndContinue(RawAnimation.begin().thenLoop("animation.veilguard.attack"));
               } else {
                  return state.isMoving()
                     ? state.setAndContinue(RawAnimation.begin().thenLoop("animation.veilguard.walk"))
                     : state.setAndContinue(RawAnimation.begin().thenLoop("animation.veilguard.idle"));
               }
            }
         )
      );
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   public void setAction(int action) {
      this.entityData.set(ACTION, action);
   }

   @Override
   public int getAction() {
      return (Integer)this.entityData.get(ACTION);
   }

   @Override
   public int getAnimationTick() {
      return (Integer)this.entityData.get(ANIMATION_TICK);
   }

   @Override
   public void setAnimationTick(int tick) {
      this.entityData.set(ANIMATION_TICK, tick);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACTION, 0);
      builder.define(ANIMATION_TICK, 0);
   }
}
