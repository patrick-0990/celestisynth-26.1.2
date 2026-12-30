package org.thecelestialworkshop.celestisynth.common.attack.breezebreaker;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class BreezebreakerWheelAttack extends BreezebreakerAttack {
   public BreezebreakerWheelAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_JUMP_ATTACK.get();
   }

   @Override
   public int getCooldown() {
      return this.buffStateModified(40);
   }

   @Override
   public int getAttackStopTime() {
      return 10;
   }

   @Override
   public boolean getCondition() {
      return !this.player.onGround();
   }

   @Override
   public void startUsing() {
      super.startUsing();
      this.useAndDamageItem(this.stack, this.level, this.player, 4);
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 10) {
         double range = 7.5;

         for (Entity entityBatch : this.level.getEntitiesOfClass(Entity.class, this.player.getBoundingBox().inflate(range, range, 3.0).move(0.0, 1.0, 0.0))) {
            if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
               this.attributeDependentAttack(this.player, target, this.stack, 1.4F, AttackHurtTypes.REGULAR);
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.WEAKNESS, 40, 1));
               this.sendExpandingParticles(this.level, ParticleTypes.POOF, target.blockPosition().above(), 45, 0.0F);
            }
         }

         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.BREEZEBREAKER_WHEEL.get(), 0.0, -1.0, 0.0);
         CSEffectEntity.createInstance(
            this.player,
            null,
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_WHEEL_IMPACT.get(),
            this.calculateXLook(this.player) * 3.0,
            1.5 + this.calculateYLook(this.player) * 3.0,
            this.calculateZLook(this.player) * 3.0
         );
         this.player.playSound((SoundEvent)CSSoundEvents.FIRE_SHOOT.get(), 1.0F, 1.0F);
         this.player.playSound((SoundEvent)CSSoundEvents.AIR_SWING.get(), 1.0F, 1.0F);
         this.player.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get());
         this.sendExpandingParticles(this.level, ParticleTypes.END_ROD, this.player.blockPosition().above(), 75, 0.0F);
      }
   }

   @Override
   public void stopUsing() {
   }
}
