package org.thecelestialworkshop.celestisynth.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.client.events.CSClientMiscEvents;

@Mixin(Minecraft.class)
public class MinecraftMixin {
   @Shadow
   @Nullable
   public LocalPlayer player;

   private MinecraftMixin() {
      throw new IllegalAccessError("Attempted to instantiate a Mixin Class!");
   }

   @Inject(
      method = "handleKeybinds",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Inventory;selected:I", shift = Shift.BEFORE),
      cancellable = true
   )
   private void celestisynth$handleKeybinds(CallbackInfo info) {
      if (!this.player.isDeadOrDying()) {
         if (CSClientMiscEvents.isMidSkill(this.player.getInventory().getSelected())) {
            info.cancel();
         }
      }
   }
}
