package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
   @Shadow
   @Final
   public Player player;

   private InventoryMixin() {
      throw new IllegalAccessError("Attempted to instantiate a Mixin Class!");
   }

   @Shadow
   public abstract ItemStack getSelected();

   @Inject(method = "setPickedItem", at = @At("HEAD"), cancellable = true)
   public void celestisynth$setPickedItem(ItemStack stack, CallbackInfo ci) {
      this.cancelCI(ci);
   }

   @Inject(method = "pickSlot", at = @At("HEAD"), cancellable = true)
   public void celestisynth$pickSlot(int slot, CallbackInfo ci) {
      this.cancelCI(ci);
      if (!ci.isCancelled()) {
         AnimationManager.playAnimation(this.player.level(), (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get());
      }
   }

   @Inject(method = "swapPaint", at = @At("HEAD"), cancellable = true)
   public void celestisynth$swapPaint(double slot, CallbackInfo ci) {
      this.cancelCI(ci);
      if (!ci.isCancelled()) {
         AnimationManager.playAnimation(this.player.level(), (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get());
      }
   }

   private void cancelCI(CallbackInfo ci) {
      ItemStack selected = this.getSelected();
      if (selected.getItem() instanceof CSWeapon) {
         CompoundTag controllerTag = StackTagUtil.elementOrNull(selected, "csController");
         if (controllerTag != null && controllerTag.getBooleanOr("cs.hasAnimationBegun", false)) {
            ci.cancel();
         }
      }
   }
}
