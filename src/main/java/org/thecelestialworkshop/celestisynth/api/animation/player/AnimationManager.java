package org.thecelestialworkshop.celestisynth.api.animation.player;

import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import javax.annotation.Nullable;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.thecelestialworkshop.celestisynth.common.network.s2c.SetAnimationPacket;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;

public class AnimationManager {
   public static void playAnimation(Level level, PlayerAnimationContainer animation) {
      playAnimation(level, animation, 0);
   }

   public static void playAnimation(Level level, PlayerAnimationContainer animation, int layerIndex) {
      if (level.isClientSide()) {
         playAnimation(animation, layerIndex);
      }
   }

   public static void playAnimation(PlayerAnimationContainer animation, int layerIndex) {
      CSNetworkManager.sendToServer(new SetAnimationPacket(layerIndex, animation.animationId()));
   }

   public static void playAnimation(@Nullable IPlayable animation, ModifierLayer<IAnimation> layer) {
      boolean isFirstPersonModelLoaded = ModList.get().isLoaded("firstpersonmod");
      if (animation == null) {
         layer.setAnimation(null);
      } else if (CSAnimator.animationData.containsValue(layer)
         || CSAnimator.otherAnimationData.containsValue(layer)
         || CSAnimator.mirroredAnimationData.containsValue(layer)) {
         layer.setAnimation(
            animation.playAnimation()
               .setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL)
               .setFirstPersonConfiguration(
                  new FirstPersonConfiguration()
                     .setShowRightArm(!isFirstPersonModelLoaded && (Boolean)CSConfigManager.CLIENT.showRightArmOnAnimate.get())
                     .setShowRightItem(!isFirstPersonModelLoaded)
                     .setShowLeftArm(!isFirstPersonModelLoaded && (Boolean)CSConfigManager.CLIENT.showLeftArmOnAnimate.get())
                     .setShowLeftItem(!isFirstPersonModelLoaded)
               )
         );
      }
   }
}
