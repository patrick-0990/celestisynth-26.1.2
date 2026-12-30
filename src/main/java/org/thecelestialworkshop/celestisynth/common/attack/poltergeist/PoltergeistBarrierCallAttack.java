package org.thecelestialworkshop.celestisynth.common.attack.poltergeist;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class PoltergeistBarrierCallAttack extends WeaponAttackInstance {
   public PoltergeistBarrierCallAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_POLTERGEIST_RETREAT.get();
   }

   @Override
   public int getCooldown() {
      return 80;
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      double range = 4.0;

      for (Entity entityBatch : this.iterateEntities(
         this.level,
         this.createAABB(
            this.player.blockPosition().offset((int)(this.calculateXLook(this.player) * 2.0), 0, (int)(this.calculateZLook(this.player) * 2.0)), range
         )
      )) {
         if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
            this.attributeDependentAttack(this.player, target, this.stack, 0.8F, AttackHurtTypes.REGULAR);
            target.playSound((SoundEvent)CSSoundEvents.SWORD_CLASH.get(), 0.25F, 0.5F);
            CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setPhantomTag(this.player, 200));
         } else if (entityBatch instanceof Projectile) {
            entityBatch.remove(RemovalReason.DISCARDED);
         }
      }

      CSEffectEntity.createInstance(
         this.player,
         null,
         (CSVisualType)CSVisualTypes.POLTERGEIST_RETREAT.get(),
         this.calculateXLook(this.player) * 2.0,
         1.0,
         this.calculateZLook(this.player) * 2.0
      );
      this.sendExpandingParticles(this.level, ParticleTypes.SOUL, this.player.blockPosition(), 45, 0.5F);
      double deltaY = this.player.onGround() ? 3.0 : 0.9;
      this.player.setDeltaMovement(this.calculateXLook(this.player) * -0.7, deltaY, this.calculateZLook(this.player) * -0.7);
      this.player.hurtMarked = true;
      this.player.playSound(SoundEvents.ENDER_CHEST_OPEN, 1.0F, 1.5F);
      this.player.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 1.5F);
      this.useAndDamageItem(this.getStack(), this.level, this.player, 2);
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
   }
}
