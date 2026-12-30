package org.thecelestialworkshop.celestisynth.common.entity.mob.natural;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.MonolithSummonedEntity;
import org.thecelestialworkshop.celestisynth.common.entity.goals.ActionStoppableMoveToTargetGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.AnimatedMeleeGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.traverser.TraverserJumpGoal;
import org.thecelestialworkshop.celestisynth.common.entity.goals.traverser.TraverserStunnedGoal;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresSlash;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class Traverser extends Monster implements GeoEntity, FixedMovesetEntity, MonolithSummonedEntity {
   private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Traverser.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(Traverser.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public StarMonolith monolith;
   public static final int ACTION_MELEE = 1;
   public static final int ACTION_MELEE_1 = 2;
   public static final int ACTION_MELEE_2 = 3;
   public static final int ACTION_JUMP = 4;
   public static final int ACTION_STUNNED = 5;
   public static final int ACTION_SPAWNED = 6;
   public int nextAttack = 1;
   public boolean enableMeleeSlashing;

   public Traverser(EntityType<? extends Monster> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new TraverserStunnedGoal(this));
      this.goalSelector
         .addGoal(
            2,
            new AnimatedMeleeGoal<>(
               this, 2, 20.0, 10.0, this.getBbWidth() + 2.5, mob -> this.nextAttack == 2 && mob.getAction() != 5, mob -> mob.getAction() != 5
            )
         );
      this.goalSelector
         .addGoal(
            2,
            new AnimatedMeleeGoal<>(
               this, 1, 20.0, 3.0, this.getBbWidth() + 1.0F, mob -> this.nextAttack == 1 && mob.getAction() != 5, mob -> mob.getAction() != 5
            )
         );
      this.goalSelector
         .addGoal(
            2,
            new AnimatedMeleeGoal<>(
               this, 3, 20.0, 13.0, this.getBbWidth() + 2.0F, mob -> this.nextAttack == 3 && mob.getAction() != 5, mob -> mob.getAction() != 5
            )
         );
      this.goalSelector.addGoal(3, new TraverserJumpGoal(this));
      this.goalSelector.addGoal(4, new ActionStoppableMoveToTargetGoal(this, 1.5, true, this.getBbWidth() + 1.0F));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector
         .addGoal(
            1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, false, (entity, level) -> !(entity instanceof Traverser) && !(entity instanceof StarMonolith))
         );
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[]{Traverser.class}));
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0)
         .add(Attributes.FOLLOW_RANGE, 128.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.ARMOR, 15.0)
         .add(Attributes.FLYING_SPEED, 1.0);
   }

   public double getAttackReachInBlocks() {
      return this.getBbWidth() + 1.0F;
   }

   public void tick() {
      super.tick();
      if (this.getAction() == 6) {
         if (this.tickCount >= 40) {
            this.resetAction();
         } else if (this.tickCount % 5 == 0) {
            for (int i = 0; i < 22.5; i++) {
               Vec3 particleDir = Vec3.ZERO.add(Mth.sin(i) * 1.2, 0.0, Mth.cos(i) * 1.2);
               ParticleUtil.sendParticle(
                  this.level(), (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(), this.position().add(particleDir), new Vec3(0.0, 1.0, 0.0)
               );
            }
         }
      }

      if (this.getAction() == 1) {
         if (this.getAnimationTick() >= 2 && this.getAnimationTick() <= 8) {
            for (int i = 0; i < 10; i++) {
               ParticleUtil.sendParticle(
                  this.level(),
                  (SimpleParticleType)CSParticleTypes.KERES_ASH.get(),
                  this.position().add(this.random.nextGaussian() * 0.1F, this.random.nextGaussian() * 0.1F, this.random.nextGaussian() * 0.1F),
                  new Vec3(0.0, 0.2, 0.0)
               );
            }
         }

         if (this.getAnimationTick() >= 10 && this.getAnimationTick() <= 15 && this.enableMeleeSlashing) {
            this.throwSlash();
         }
      }
   }

   public boolean doHurtTarget(ServerLevel hurtLevel, Entity pEntity) {
      boolean flag = super.doHurtTarget(hurtLevel, pEntity);
      this.playSound((SoundEvent)CSSoundEvents.SLASH_WATER.get(), 0.2F, 1.2F);
      this.loopAttack();
      if (this.getAction() == 1) {
         Vec3 retreatVector = this.position().subtract(pEntity.position()).normalize().scale(2.0);
         this.setDeltaMovement(retreatVector.x(), this.getDeltaMovement().y(), retreatVector.z());
         this.playSound(SoundEvents.WITHER_SHOOT, 0.6F, 0.5F);
         this.enableMeleeSlashing = flag;
      } else {
         this.enableMeleeSlashing = false;
      }

      if (flag) {
         this.heal((float)(0.35F + this.random.nextGaussian() * 0.25));
      }

      Vec3 retreatVector = this.position().subtract(pEntity.position()).normalize().scale(0.5 + this.random.nextGaussian() * 0.2);
      if (this.getAction() == 3) {
         this.setDeltaMovement(retreatVector.reverse().x(), this.getDeltaMovement().y(), retreatVector.reverse().z());
      }

      if (this.getAction() == 2) {
         this.setDeltaMovement(retreatVector.x(), this.getDeltaMovement().y(), retreatVector.z());
      }

      return flag;
   }

   public boolean hurtServer(ServerLevel hurtLevel, DamageSource pSource, float pAmount) {
      if (this.getAction() == 6 && !pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      if (this.getAction() == 1 && this.getAnimationTick() >= 5 && this.getAnimationTick() <= 20) {
         if (this.level() instanceof ServerLevel server) {
            server.playSeededSound(
               null,
               this,
               BuiltInRegistries.SOUND_EVENT.wrapAsHolder((SoundEvent)CSSoundEvents.SWORD_CLASH.get()),
               SoundSource.NEUTRAL,
               0.2F,
               1.0F,
               server.getRandom().nextLong()
            );
         }

         for (int i = 0; i < 22.5; i++) {
            Vec3 particleDir = Vec3.ZERO.add(Mth.sin(i), Mth.cos(i), 0.0).scale(0.9);
            Vec3 rotated = particleDir.xRot(-this.getXRot() * (float) (Math.PI / 180.0)).yRot(-this.getYRot() * (float) (Math.PI / 180.0));
            ParticleUtil.sendParticle(
               this.level(),
               (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(),
               this.position().add(0.0, 0.75, 0.0).add(this.getLookAngle().scale(2.0)),
               rotated
            );
         }

         pAmount *= 0.5F;
         this.resetAction();
      }

      boolean flag = super.hurtServer(hurtLevel, pSource, pAmount);
      if (pSource.is(DamageTypeTags.IS_FALL) || pSource.is(DamageTypeTags.IS_FIRE)) {
         flag = false;
      }

      if (flag) {
         this.loopAttack();
         if (this.hasNoAction()) {
            this.setAction(4);
         }
      }

      return flag;
   }

   protected void playStepSound(BlockPos pPos, BlockState pState) {
      super.playStepSound(pPos, pState);
      this.playSound((SoundEvent)CSSoundEvents.TRAVERSER_STEP.get(), 0.2F, 1.3F);
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return (SoundEvent)CSSoundEvents.TRAVERSER_STEP.get();
   }

   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return (SoundEvent)CSSoundEvents.TRAVERSER_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)CSSoundEvents.TRAVERSER_DEATH.get();
   }

   protected float getSoundVolume() {
      return 0.2F;
   }

   public float getVoicePitch() {
      return 1.3F + this.random.nextFloat() * 0.3F;
   }

   public boolean isNoAi() {
      return super.isNoAi() || this.getAction() == 6;
   }

   public void onAddedToLevel() {
      super.onAddedToLevel();
      this.playSound((SoundEvent)CSSoundEvents.SWORD_SWING_FIRE.get(), 0.2F, 1.0F);
   }

   public void loopAttack() {
      switch (this.getAction()) {
         case 1:
            this.nextAttack = 2;
            break;
         case 2:
            this.nextAttack = 3;
            break;
         case 3:
            this.nextAttack = 1;
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>("base_controller", 2, state -> {
         if (this.getAction() == 6) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.spawn"));
         } else if (this.getAction() == 5) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.stunned"));
         } else if (this.getAction() == 4) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.jump"));
         } else if (this.getAction() == 3) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.melee3"));
         } else if (this.getAction() == 2) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.melee2"));
         } else if (this.getAction() == 1) {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.melee"));
         } else if (state.isMoving()) {
            state.setControllerSpeed(2.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.walk"));
         } else {
            state.setControllerSpeed(1.0F);
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.traverser.idle"));
         }
      }));
   }

   public void throwSlash() {
      if (this.getTarget() != null) {
         this.playSound((SoundEvent)CSSoundEvents.SLASH_WATER.get(), 0.2F, 1.0F);
         KeresSlash slash = new KeresSlash((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_SLASH.get(), this, this.level());
         slash.snapTo(this.position().add(0.0, 0.5, 0.0));
         slash.baseDamage = 0.2F;
         slash.setRoll((float)(this.getRandom().nextGaussian() * 360.0));
         slash.shoot(this.getTarget().getX() - this.getX(), this.getTarget().getY() - this.getY(), this.getTarget().getZ() - this.getZ(), 2.0F, 3.0F);
         this.level().addFreshEntity(slash);
      }
   }

   public void die(DamageSource pDamageSource) {
      super.die(pDamageSource);
      this.resetAction();
   }

   protected void tickDeath() {
      super.tickDeath();
      this.resetAction();
   }

   public void readAdditionalSaveData(ValueInput pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (pCompound.getInt("monolith").isPresent()) {
         this.setMonolith(this.level().getEntity(pCompound.getIntOr("monolith", 0)) instanceof StarMonolith starMonolith ? starMonolith : null);
      }
   }

   public void addAdditionalSaveData(ValueOutput pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("monolith", this.getMonolith() != null ? this.getMonolith().getId() : 0);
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

   @Override
   public void setMonolith(@Nullable StarMonolith monolith) {
      this.monolith = monolith;
   }

   @Nullable
   @Override
   public StarMonolith getMonolith() {
      return this.monolith;
   }
}
