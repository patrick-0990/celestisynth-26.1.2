package org.thecelestialworkshop.celestisynth.mixin;

import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.thecelestialworkshop.celestisynth.common.registry.CSRarityTypes;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;

@Mixin(Rarity.class)
public class RarityMixin {
   @Inject(method = "getStyleModifier", at = @At("HEAD"), cancellable = true, remap = false)
   public void getStyleModifier(CallbackInfoReturnable<UnaryOperator<Style>> cir) {
      if (Minecraft.getInstance().player != null) {
         int tickCount = Minecraft.getInstance().player.tickCount;
         if (this == CSRarityTypes.celestial()) {
            cir.setReturnValue((UnaryOperator)style -> ExtraUtil.getCelestialStyle(style, tickCount));
         }
      }
   }
}
