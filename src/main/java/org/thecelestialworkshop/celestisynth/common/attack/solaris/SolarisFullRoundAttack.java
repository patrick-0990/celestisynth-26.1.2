package org.thecelestialworkshop.celestisynth.common.attack.solaris;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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

public class SolarisFullRoundAttack extends WeaponAttackInstance {
   public static final String DIRECTION_INDEX_KEY = "cs.directionIndex";

   public SolarisFullRoundAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_SOLARIS_SPIN.get();
   }

   @Override
   public int getCooldown() {
      return 70;
   }

   @Override
   public int getAttackStopTime() {
      return 80;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.getTagController().putInt("cs.directionIndex", this.player.getRandom().nextInt(2));
      this.useAndDamageItem(this.getStack(), this.level, this.player, 2);
      this.chantMessage(this.player, "solaris", 30, Color.WHITE.argbInt());
   }

   @Override
   public void stopUsing() {
      this.getTagController().putInt("cs.directionIndex", this.player.getRandom().nextInt(2));
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 13) {
         this.player.playSound((SoundEvent)CSSoundEvents.STEP.get());

         for (int i = 0; i < 15; i++) {
            RandomSource rand = this.level.getRandom();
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
         this.chantMessage(this.player, "solaris1", 20, Color.ORANGE.argbInt());
      }

      if (this.getTimerProgress() > 0 && this.getTimerProgress() < 24) {
         ParticleUtil.sendParticles(this.level, ParticleTypes.FLAME, this.player.getX(), this.player.getY(), this.player.getZ(), 0, 0.0, 0.1, 0.0);
         this.player.setDeltaMovement(0.0, 0.0, 0.0);
         this.player.hurtMarked = true;
      } else if (this.getTimerProgress() > 23 && this.getTimerProgress() < 60) {
         BlockPos blockPosForAttack = this.player.blockPosition();
         int range = 4;

         for (LivingEntity target : this.level
            .getEntitiesOfClass(
               LivingEntity.class,
               AABB.encapsulatingFullBlocks(blockPosForAttack.offset(-range, -range, -range), blockPosForAttack.offset(range, range, range))
            )) {
            if (target != this.player && !this.player.isAlliedTo(target) && target.isAlive()) {
               this.attributeDependentAttack(this.player, target, this.stack, 0.23F, AttackHurtTypes.RAPID_NO_KB);
               target.igniteForSeconds(5.0F);
            }
         }

         if (this.getTagController().getIntOr("cs.directionIndex", 0) == 0) {
            this.movePlayerInCircularMotion(this.player, this.getTimerProgress(), false);
         } else if (this.getTagController().getIntOr("cs.directionIndex", 0) == 1) {
            this.movePlayerInCircularMotion(this.player, this.getTimerProgress(), true);
         }

         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.SOLARIS_BLITZ.get(), 0.0, 2.5, 0.0);
         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.SOLARIS_AIR.get());
         this.dashSound(1.0 + this.player.getRandom().nextGaussian() / 2.0);
         BlockPos playerPos = this.player.blockPosition();
         double radius = 3.0;
         double particleCount = 30.0;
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
               ParticleUtil.sendParticles(this.level, ParticleTypes.FLAME, x + 0.5, y, z + 0.5, 0, motionX, motionY, motionZ);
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

   private void movePlayerInCircularMotion(Player player, int tick, boolean isRight) {
      double radius = 1.5;
      double forwardX = Math.sin(Math.toRadians(player.getYRot()));
      double forwardZ = -Math.cos(Math.toRadians(player.getYRot()));
      double perpendicularX = -forwardZ;
      double perpendicularZ = forwardX;
      double angle = (tick - 45) / 25.0 * Math.PI * 2.0;
      double offsetX = radius * Math.cos(angle);
      double offsetZ = radius * Math.sin(angle);
      double finalX = isRight ? player.getX() + forwardX * offsetX - perpendicularX * offsetZ : player.getX() + forwardX * offsetX + perpendicularX * offsetZ;
      double finalZ = isRight ? player.getZ() + forwardZ * offsetX - perpendicularZ * offsetZ : player.getZ() + forwardZ * offsetX + perpendicularZ * offsetZ;
      player.setDeltaMovement(finalX - player.getX(), player.getDeltaMovement().y, finalZ - player.getZ());
   }
}
