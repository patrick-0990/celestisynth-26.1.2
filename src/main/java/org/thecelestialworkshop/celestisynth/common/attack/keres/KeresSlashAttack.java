package org.thecelestialworkshop.celestisynth.common.attack.keres;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastKeresSlashWave;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.EnchantmentUtil;

public class KeresSlashAttack extends WeaponAttackInstance {
   public KeresSlashAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return switch (this.level.getRandom().nextInt(3)) {
         case 1 -> (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_SLASH_1.get();
         case 2 -> (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_SLASH_2.get();
         default -> (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_SLASH.get();
      };
   }

   @Override
   public boolean sameAnimationForBothHands() {
      return true;
   }

   @Override
   public int getCooldown() {
      return 5;
   }

   @Override
   public int getAttackStopTime() {
      return 5;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isShiftKeyDown() && this.heldDuration < 200;
   }

   @Override
   public void startUsing() {
      this.player.playSound((SoundEvent)CSSoundEvents.SLASH_WATER.get(), 0.1F, (float)(1.5 + this.player.getRandom().nextDouble() * 0.5));
      if (!this.level.isClientSide()) {
         SkillCastKeresSlashWave wave = (SkillCastKeresSlashWave)((EntityType)CSEntityTypes.KERES_SLASH_WAVE.get()).create(this.level, EntitySpawnReason.TRIGGERED);
         wave.setOwner(this.player);
         wave.snapTo(this.player.position());
         wave.damage = this.calculateAttributeDependentDamage(this.player, this.stack, 0.1F);
         wave.lifespan = this.heldDuration / 6 + this.level.getRandom().nextInt(3);
         if (EnchantmentUtil.level(this.stack, Enchantments.MULTISHOT) > 0) {
            wave.hasMultishot = true;
         }

         this.level.addFreshEntity(wave);
      }

      Vec3 add = this.player.getDeltaMovement().normalize().scale(this.player.onGround() ? 2.0 : 1.25);
      this.player.setDeltaMovement(add.x(), 0.0, add.z());
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
   }
}
