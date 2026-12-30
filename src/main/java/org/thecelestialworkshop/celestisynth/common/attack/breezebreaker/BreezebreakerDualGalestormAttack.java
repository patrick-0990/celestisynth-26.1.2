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

public class BreezebreakerDualGalestormAttack extends BreezebreakerAttack {
   public BreezebreakerDualGalestormAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_NORMAL_DOUBLE.get();
   }

   @Override
   public int getCooldown() {
      return this.buffStateModified(15);
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isSprinting() && !this.player.isCrouching() && this.player.onGround() && this.heldDuration > 5;
   }

   @Override
   public void startUsing() {
      super.startUsing();
      this.useAndDamageItem(this.stack, this.level, this.player, 2);
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 6 || this.getTimerProgress() == 11) {
         double range = 6.0;

         for (Entity entityBatch : this.iterateEntities(
            this.level,
            this.createAABB(
               this.player.blockPosition().offset((int)(this.calculateXLook(this.player) * 3.0), 1, (int)(this.calculateZLook(this.player) * 3.0)), range
            )
         )) {
            if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
               this.attributeDependentAttack(this.player, target, this.stack, 1.3F, AttackHurtTypes.RAPID);
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.WEAKNESS, 40, 1));
               this.sendExpandingParticles(this.level, ParticleTypes.POOF, target.blockPosition().above(), 15, 0.0F);
            }
         }

         this.player.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get());
         if (this.getTimerProgress() == 6) {
            CSEffectEntity.createInstance(
               this.player,
               null,
               (CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH.get(),
               this.calculateXLook(this.player),
               0.0,
               this.calculateZLook(this.player)
            );
         } else {
            CSEffectEntity.createInstance(
               this.player,
               null,
               (CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH_INVERTED.get(),
               this.calculateXLook(this.player),
               0.0,
               this.calculateZLook(this.player)
            );
         }

         this.player.playSound((SoundEvent)CSSoundEvents.AIR_SWING.get(), 1.0F, 1.0F);
      }
   }

   @Override
   public void stopUsing() {
   }
}
