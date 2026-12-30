package org.thecelestialworkshop.celestisynth.common.attack.breezebreaker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class BreezebreakerWindRoarAttack extends BreezebreakerAttack {
   public BreezebreakerWindRoarAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_SPRINT_ATTACK.get();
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
      return this.player.isSprinting();
   }

   @Override
   public void startUsing() {
      super.startUsing();
      this.useAndDamageItem(this.stack, this.level, this.player, 5);
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 10) {
         this.sendExpandingParticles(this.level, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.player.blockPosition(), 45, 0.01F);

         for (LivingEntity target : this.getEntitiesInLine(this.player, 10.0)) {
            if (target != this.player) {
               double targetDist = target.distanceTo(this.player);
               this.attributeDependentAttack(this.player, target, this.stack, 2.0F + (float)targetDist * 0.075F, AttackHurtTypes.NO_KB);
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.WEAKNESS, 60, 2));
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
               this.sendExpandingParticles(this.level, ParticleTypes.FIREWORK, this.player.blockPosition().above(), 45, 0.2F);
            }
         }

         double speed = 7.0;

         for (float distii = 0.0F; distii < speed; distii += 0.25F) {
            BlockPos newPos = new BlockPos(
               (int)(this.player.getX() + this.calculateXLook(this.player) * distii),
               (int)this.player.getY(),
               (int)(this.player.getZ() + this.calculateZLook(this.player) * distii)
            );
            if (!this.level.isEmptyBlock(newPos)) {
               speed = distii;
               break;
            }
         }

         Vec3 delta = new Vec3(this.calculateXLook(this.player) * speed, 0.0, this.calculateZLook(this.player) * speed);
         this.player
            .snapTo(
               this.player.getX() + this.calculateXLook(this.player) * speed, this.player.getY(), this.player.getZ() + this.calculateZLook(this.player) * speed
            );
         double[] multipliers = new double[]{2.0, 1.5, 1.0, 0.5, 0.0};
         CSVisualType[] effectTypes = new CSVisualType[]{
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_DASH.get(),
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_DASH_2.get(),
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_DASH_3.get(),
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_DASH_3.get(),
            (CSVisualType)CSVisualTypes.BREEZEBREAKER_DASH_3.get()
         };

         for (int i = 0; i < multipliers.length; i++) {
            int yOffset = i > 1 ? 1 : 0;
            CSEffectEntity.createInstance(this.player, null, effectTypes[i], delta.x() * multipliers[i], yOffset, delta.z() * multipliers[i]);
         }

         this.player.playSound((SoundEvent)SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.5F);
         this.player.playSound((SoundEvent)CSSoundEvents.IMPACT_HIT.get(), 1.0F, 1.0F);
         this.player.playSound((SoundEvent)CSSoundEvents.STEP.get(), 1.0F, 1.0F);
      }
   }

   @Override
   public void stopUsing() {
   }
}
