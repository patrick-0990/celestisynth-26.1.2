package org.thecelestialworkshop.celestisynth.common.attack.frostbound;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.item.weapons.FrostboundItem;

public abstract class FrostboundAttack extends WeaponAttackInstance {
   public FrostboundAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   public FrostboundAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   public void shootShard(int amount) {
      for (int i = 0; i < amount; i++) {
         double xx = this.level.getRandom().nextGaussian() * 1.5;
         double yy = this.level.getRandom().nextGaussian() * 1.5;
         double zz = this.level.getRandom().nextGaussian() * 1.5;
         this.shootShard(xx, yy, zz);
      }

      if (FrostboundItem.getShard(this.player) != ItemStack.EMPTY) {
         this.player.playSound(SoundEvents.BLAZE_SHOOT);
      }
   }

   public void shootShard(double xx, double yy, double zz) {
      FrostboundItem.shootShard(this, this.stack, this.player, this.level, xx, yy, zz);
   }
}
