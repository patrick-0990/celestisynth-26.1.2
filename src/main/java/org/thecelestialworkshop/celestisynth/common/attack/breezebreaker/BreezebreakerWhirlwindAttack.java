package org.thecelestialworkshop.celestisynth.common.attack.breezebreaker;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastBreezebreakerTornado;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;

public class BreezebreakerWhirlwindAttack extends BreezebreakerAttack {
   public BreezebreakerWhirlwindAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      if (this.player.getMainHandItem() == this.stack && this.player.getOffhandItem() != this.stack) {
         return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_SHIFT_RIGHT.get();
      } else if (this.player.getOffhandItem() == this.stack && this.player.getMainHandItem() != this.stack) {
         return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_SHIFT_LEFT.get();
      } else if (this.player.getOffhandItem() == this.stack && this.player.getMainHandItem() == this.stack) {
         boolean shouldShiftRight = this.player.getRandom().nextBoolean();
         return shouldShiftRight
            ? (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_SHIFT_RIGHT.get()
            : (PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_SHIFT_LEFT.get();
      } else {
         return (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get();
      }
   }

   @Override
   public void startUsing() {
      super.startUsing();
      this.useAndDamageItem(this.stack, this.level, this.player, 3);
   }

   @Override
   public int getCooldown() {
      return this.buffStateModified(35);
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return this.player.isCrouching();
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 10) {
         this.player.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get());
         this.player.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get());
         if (!this.level.isClientSide()) {
            SkillCastBreezebreakerTornado tornadoSkillCast = (SkillCastBreezebreakerTornado)((EntityType)CSEntityTypes.BREEZEBREAKER_TORNADO.get())
               .create(this.level, EntitySpawnReason.TRIGGERED);
            tornadoSkillCast.setOwnerUUID(this.player.getUUID());
            tornadoSkillCast.setAngleX((float)this.calculateXLook(this.player));
            tornadoSkillCast.setAngleY((float)this.calculateYLook(this.player));
            tornadoSkillCast.setAngleZ((float)this.calculateZLook(this.player));
            tornadoSkillCast.setAddAngleX((float)this.calculateXLook(this.player));
            tornadoSkillCast.setAddAngleY((float)this.calculateYLook(this.player));
            tornadoSkillCast.setAddAngleZ((float)this.calculateZLook(this.player));
            tornadoSkillCast.snapTo(this.player.getX(), this.player.getY() + 1.0, this.player.getZ());
            tornadoSkillCast.damage = this.calculateAttributeDependentDamage(this.player, this.stack, 0.1F);
            this.level.addFreshEntity(tornadoSkillCast);
         }
      }
   }

   @Override
   public void stopUsing() {
   }
}
