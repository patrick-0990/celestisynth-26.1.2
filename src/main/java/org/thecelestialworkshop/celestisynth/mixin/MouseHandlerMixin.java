package org.thecelestialworkshop.celestisynth.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.client.events.CSClientMiscEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;

/**
 * Hotbar scrolling, which 1.21.1 handled in Inventory#swapPaint (removed in 1.21.5): it is ignored while a weapon
 * skill plays, and otherwise clears the current player animation, as before.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @WrapWithCondition(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
   private boolean celestisynth$scrollHotbar(Inventory inventory, int slot) {
      if (CSClientMiscEvents.isMidSkill(inventory.getSelectedItem())) {
         return false;
      }

      AnimationManager.playAnimation(this.minecraft.player.level(), (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get());
      return true;
   }
}
