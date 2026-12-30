package org.thecelestialworkshop.celestisynth.common.attack.breezebreaker;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;

public abstract class BreezebreakerAttack extends WeaponAttackInstance {
   public BreezebreakerAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   public void addComboPoint() {
      if (this.getTagExtras().getIntOr("cs.bbCombo", 0) < 15) {
         this.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP);
         this.getTagExtras().putInt("cs.bbCombo", this.getTagExtras().getIntOr("cs.bbCombo", 0) + 1);
      } else {
         this.player.playSound(SoundEvents.BEACON_ACTIVATE);
         this.getTagExtras().putBoolean("cs.bbBuffState", !this.getTagExtras().getBooleanOr("cs.bbBuffState", false));
         this.getTagExtras().putInt("cs.bbCombo", 0);
      }
   }

   @Override
   public void startUsing() {
      this.addComboPoint();
   }

   public int buffStateModified(int originalValue) {
      return this.getTagExtras().getBooleanOr("cs.bbBuffState", false) ? originalValue / 2 : originalValue;
   }
}
