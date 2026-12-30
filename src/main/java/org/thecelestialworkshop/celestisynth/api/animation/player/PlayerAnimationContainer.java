package org.thecelestialworkshop.celestisynth.api.animation.player;

import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record PlayerAnimationContainer(@NotNull ResourceLocation animationId) {
   public IPlayable asAnimation() {
      return PlayerAnimationRegistry.getAnimation(this.animationId);
   }
}
