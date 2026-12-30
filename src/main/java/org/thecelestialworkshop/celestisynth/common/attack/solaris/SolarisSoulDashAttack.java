package org.thecelestialworkshop.celestisynth.common.attack.solaris;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import org.thecelestialworkshop.celestisynth.util.Color;

public class SolarisSoulDashAttack extends WeaponAttackInstance {
   public static final String STARTED = "cs.hasStartedSoulDash";
   public static final String HEAD_ROT_LOCK_KEY = "cs.headRotLock";

   public SolarisSoulDashAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_SOLARIS_SPIN.get();
   }

   @Override
   public int getCooldown() {
      return 130;
   }

   @Override
   public int getAttackStopTime() {
      return 80;
   }

   @Override
   public boolean getCondition() {
      return this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.getTagController().putBoolean("cs.hasStartedSoulDash", true);
      this.getTagController().putFloat("cs.headRotLock", this.player.getYRot());
      this.useAndDamageItem(this.getStack(), this.level, this.player, 3);
      this.chantMessage(this.player, "solaris2", 30, Color.WHITE.argbInt());
   }

   @Override
   public void stopUsing() {
      this.getTagController().putBoolean("cs.hasStartedSoulDash", false);
      this.getTagController().putFloat("cs.headRotLock", 0.0F);
   }

   @Override
   public void tickAttack() {
      RandomSource rand = this.level.getRandom();
      if (this.getTimerProgress() == 13) {
         this.player.playSound((SoundEvent)CSSoundEvents.STEP.get());

         for (int i = 0; i < 15; i++) {
            ParticleUtil.sendParticles(
               this.level,
               ParticleTypes.LARGE_SMOKE,
               this.player.getX(),
               this.player.getY(),
               this.player.getZ(),
               0,
               (-1.0F + rand.nextFloat() * 2.0F) * 0.5,
               0.1,
               (-1.0F + rand.nextFloat() * 2.0F) * 0.5
            );
         }
      }

      if (this.getTimerProgress() == 23) {
         this.chantMessage(this.player, "solaris3", 20, Color.CYAN.argbInt());
      }

      if (this.getTimerProgress() > 0 && this.getTimerProgress() < 24) {
         ParticleUtil.sendParticles(
            this.level,
            ParticleTypes.SOUL_FIRE_FLAME,
            this.player.getX(),
            this.player.getY(),
            this.player.getZ(),
            0,
            -1.0F + rand.nextFloat() * 2.0F,
            0.1,
            -1.0F + rand.nextFloat() * 2.0F
         );
         this.player.setDeltaMovement(0.0, 0.0, 0.0);
         this.player.hurtMarked = true;
      } else if (this.getTimerProgress() > 23 && this.getTimerProgress() < 60) {
         BlockPos blockPosForAttack = this.player.blockPosition();
         int range = 7;

         for (LivingEntity target : this.level
            .getEntitiesOfClass(
               LivingEntity.class,
               AABB.encapsulatingFullBlocks(blockPosForAttack.offset(-range, -range, -range), blockPosForAttack.offset(range, range, range))
            )) {
            if (target != this.player && !this.player.isAlliedTo(target) && target.isAlive()) {
               this.attributeDependentAttack(this.player, target, this.stack, 0.18F, AttackHurtTypes.RAPID_NO_KB);
               target.igniteForSeconds(5.0F);
            }
         }

         this.movePlayerInStraightMotion(this.player, this.getTagController().getIntOr("cs.headRotLock", 0));
         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.SOLARIS_BLITZ_SOUL.get(), 0.0, 2.5, 0.0);
         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.SOLARIS_AIR_LARGE.get());
         this.dashSound(0.5 + this.player.getRandom().nextGaussian() / 2.0);
         BlockPos playerPos = this.player.blockPosition();
         double radius = 3.0;
         double particleCount = 50.0;
         double angleIncrement = (Math.PI * 2) / particleCount;

         for (int i = 0; i < particleCount; i++) {
            double angle = i * angleIncrement;
            double rotationX = this.level.getRandom().nextDouble() * 360.0;
            double rotationZ = this.level.getRandom().nextDouble() * 360.0;
            double x = playerPos.getX() + radius * Math.cos(angle);
            double y = playerPos.getY() + 1.5;
            double z = playerPos.getZ() + radius * Math.sin(angle);
            double motionX = Math.sin(Math.toRadians(rotationX)) * Math.cos(Math.toRadians(rotationZ));
            double motionY = Math.sin(Math.toRadians(rotationZ));
            double motionZ = Math.cos(Math.toRadians(rotationX)) * Math.cos(Math.toRadians(rotationZ));
            if (!this.level.isClientSide()) {
               ParticleUtil.sendParticles((ServerLevel)this.level, ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y, z + 0.5, 0, motionX, motionY, motionZ);
            }
         }
      }
   }

   private void dashSound(double pitch) {
      if (this.player.getRandom().nextBoolean()) {
         if (this.player.getRandom().nextBoolean()) {
            this.player.playSound((SoundEvent)CSSoundEvents.SWORD_SWING.get(), 0.2F, (float)pitch);
         } else {
            this.player.playSound((SoundEvent)CSSoundEvents.AIR_SWING.get(), 0.2F, (float)pitch);
         }
      } else if (this.player.getRandom().nextBoolean()) {
         this.player.playSound((SoundEvent)CSSoundEvents.SWORD_SWING_FIRE.get(), 0.2F, (float)pitch);
      } else {
         this.player.playSound((SoundEvent)CSSoundEvents.IMPACT_HIT.get(), 0.2F, (float)pitch);
      }
   }

   private void movePlayerInStraightMotion(Player player, float yRot) {
      double speed = 1.5;
      double lookX = -Math.sin(Math.toRadians(yRot));
      double lookZ = Math.cos(Math.toRadians(yRot));
      double motionX = lookX * speed;
      double motionZ = lookZ * speed;
      player.setDeltaMovement(motionX, player.getDeltaMovement().y, motionZ);
   }
}
