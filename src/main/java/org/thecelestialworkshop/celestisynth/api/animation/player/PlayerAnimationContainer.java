package org.thecelestialworkshop.celestisynth.api.animation.player;

import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranimcore.animation.Animation;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Reference to a player animation loaded by Player Animation Library from
 * {@code assets/<namespace>/player_animations/*.json}.
 */
public record PlayerAnimationContainer(@NotNull Identifier animationId) {
   public @Nullable Animation asAnimation() {
      return PlayerAnimResources.getAnimation(this.animationId);
   }
}
