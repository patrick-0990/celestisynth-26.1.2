package org.thecelestialworkshop.celestisynth.common.attack.aquaflora;

import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class AquafloraPetalPiercesAttack extends AquafloraAttack {
   public AquafloraPetalPiercesAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_AQUAFLORA_PIERCE_RIGHT.get();
   }

   @Override
   public boolean sameAnimationForBothHands() {
      return true;
   }

   @Override
   public int getCooldown() {
      return 20;
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return !this.getTagController().getBooleanOr("cs.checkPassiveIfBlooming", false) && !this.player.isCrouching();
   }

   @Override
   public void startUsing() {
      CSEffectEntity.createInstance(
         this.player,
         null,
         (CSVisualType)CSVisualTypes.AQUAFLORA_PIERCE_START.get(),
         this.calculateXLook(this.player) * 3.0,
         1.2 + this.calculateYLook(this.player) * 3.0,
         this.calculateZLook(this.player) * 3.0
      );
      this.player.playSound((SoundEvent)CSSoundEvents.BLING.get(), 0.15F, 0.5F);
      if (this.level.isClientSide()) {
         this.shakeScreens(this.player, 15, 5, 0.02F);
      }
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() >= 0 && this.getTimerProgress() <= 15) {
         this.player.playSound((SoundEvent)CSSoundEvents.AIR_SWING.get(), 0.25F, 1.3F + this.level.getRandom().nextFloat());
         CSEffectEntity.createInstance(
            this.player,
            null,
            (CSVisualType)CSVisualTypes.AQUAFLORA_STAB.get(),
            -0.5 + this.level.getRandom().nextDouble() + this.calculateXLook(this.player) * 3.0,
            -0.5 + this.level.getRandom().nextDouble() + (2.0 + this.calculateYLook(this.player) * 3.0),
            -0.5 + this.level.getRandom().nextDouble() + this.calculateZLook(this.player) * 3.0
         );
         List<Entity> entities = this.iterateEntities(
            this.level,
            this.createAABB(
               this.player
                  .blockPosition()
                  .offset(
                     (int)(this.calculateXLook(this.player) * 4.5),
                     (int)(1.0 + this.calculateYLook(this.player) * 4.5),
                     (int)(this.calculateZLook(this.player) * 4.5)
                  ),
               2.0
            )
         );
         entities.addAll(
            this.iterateEntities(
               this.level,
               this.createAABB(
                  this.player
                     .blockPosition()
                     .offset(
                        (int)(this.calculateXLook(this.player) * 3.0),
                        (int)(1.0 + this.calculateYLook(this.player) * 3.0),
                        (int)(this.calculateZLook(this.player) * 3.0)
                     ),
                  2.0
               )
            )
         );
         entities.addAll(
            this.iterateEntities(
               this.level,
               this.createAABB(
                  this.player
                     .blockPosition()
                     .offset(
                        (int)(this.calculateXLook(this.player) * 1.5),
                        (int)(1.0 + this.calculateYLook(this.player) * 1.5),
                        (int)(this.calculateZLook(this.player) * 1.5)
                     ),
                  2.0
               )
            )
         );
         if (!entities.isEmpty()) {
            this.player.playSound((SoundEvent)CSSoundEvents.BLING.get(), 0.15F, 1.0F + this.level.getRandom().nextFloat());
         }

         for (Entity entityBatch : entities) {
            if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
               this.attributeDependentAttack(this.player, target, this.stack, 0.1F, AttackHurtTypes.RAPID_NO_KB);
               this.createHitEffect(this.getStack(), this.level, this.player, target);
            }
         }
      }
   }

   @Override
   public void stopUsing() {
   }
}
