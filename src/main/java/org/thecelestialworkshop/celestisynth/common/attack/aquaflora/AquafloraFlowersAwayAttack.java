package org.thecelestialworkshop.celestisynth.common.attack.aquaflora;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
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

public class AquafloraFlowersAwayAttack extends AquafloraAttack {
   public AquafloraFlowersAwayAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_POLTERGEIST_RETREAT.get();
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
      return this.getTagController().getBooleanOr("cs.checkPassiveIfBlooming", false) && this.player.isCrouching();
   }

   @Override
   public void startUsing() {
      this.sendExpandingParticles(this.level, ParticleTypes.END_ROD, this.player.getX(), this.player.getY(), this.player.getZ(), 55, 1.2F);
      CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.AQUAFLORA_FLOWER.get(), 0.0, -1.0, 0.0);
      List<Entity> entities = this.iterateEntities(this.level, this.createAABB(this.player.blockPosition(), 12.0));
      this.player.playSound((SoundEvent)CSSoundEvents.BLING.get(), 0.4F, 0.5F);

      for (Entity target : entities) {
         if (target instanceof LivingEntity lt && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
            CSEffectEntity.createInstance(this.player, target, (CSVisualType)CSVisualTypes.AQUAFLORA_FLOWER_BIND.get());
            this.attributeDependentAttack(this.player, lt, this.stack, 0.5F, AttackHurtTypes.NO_KB);
            target.setDeltaMovement(
               (this.player.getX() - target.getX()) * 0.35, (this.player.getY() - target.getY()) * 0.35, (this.player.getZ() - target.getZ()) * 0.35
            );
         }
      }
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
      this.getTagController().putBoolean("cs.checkPassiveIfBlooming", false);
   }
}
