package org.thecelestialworkshop.celestisynth.common.attack.aquaflora;

import java.util.List;
import net.minecraft.sounds.SoundEvents;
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
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class AquafloraBlastOffAttack extends AquafloraAttack {
   public AquafloraBlastOffAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_AQUAFLORA_BASH.get();
   }

   @Override
   public int getCooldown() {
      return 30;
   }

   @Override
   public int getAttackStopTime() {
      return 0;
   }

   @Override
   public boolean getCondition() {
      return !this.getTagController().getBooleanOr("cs.checkPassiveIfBlooming", false) && this.player.isCrouching();
   }

   @Override
   public void startUsing() {
      List<Entity> surroundingEntities = this.iterateEntities(
         this.level,
         this.createAABB(
            this.player
               .blockPosition()
               .offset(
                  (int)(this.calculateXLook(this.player) * 4.0),
                  (int)(2.0 + this.calculateYLook(this.player) * 3.0),
                  (int)(this.calculateZLook(this.player) * 4.0)
               ),
            3.0
         )
      );
      this.player.playSound(SoundEvents.WITHER_BREAK_BLOCK, 0.7F, 1.5F);
      CSEffectEntity.createInstance(
         this.player,
         null,
         (CSVisualType)CSVisualTypes.AQUAFLORA_BASH.get(),
         this.calculateXLook(this.player) * 2.0,
         1.5,
         this.calculateZLook(this.player) * 2.0
      );

      for (Entity entityBatch : surroundingEntities) {
         if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
            target.setDeltaMovement((target.getX() - this.player.getX()) * 0.4, 1.0, (target.getZ() - this.player.getZ()) * 0.4);
            this.attributeDependentAttack(this.player, target, this.stack, 1.3F, AttackHurtTypes.NO_KB);
            this.createHitEffect(this.getStack(), this.level, this.player, target);
            CSWeaponUtil.disableRunningWeapon(target);
         }
      }

      double check = this.player.onGround() ? 0.3 : 0.14;
      if (this.level.isClientSide()) {
         this.shakeScreens(this.player, 3, 2, 0.015F);
      }

      this.player.setDeltaMovement(this.player.getDeltaMovement().add(this.calculateXLook(this.player) * check, 0.0, this.calculateZLook(this.player) * check));
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
      this.getTagController().putBoolean("cs.checkPassiveIfBlooming", true);
   }
}
