package org.thecelestialworkshop.celestisynth.api.animation.player;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.animation.layered.ModifierLayer;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.enums.PlayState;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Avatar;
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

   /**
    * Plays {@code animation} on one of the player's Celestisynth layers, or clears the layer when it is null.
    *
    * <p>Player Animator played an {@code IPlayable} directly on the layer; with Player Animation Library each
    * play gets its own {@link PlayerAnimationController} that runs the animation once as a triggered animation.
    */
   public static void playAnimation(@Nullable Animation animation, Avatar player, ModifierLayer<IAnimation> layer) {
      if (layer == null) {
         return;
      }

      if (animation == null) {
         layer.setAnimation(null);
      } else if (CSAnimator.animationData.containsValue(layer)
         || CSAnimator.otherAnimationData.containsValue(layer)
         || CSAnimator.mirroredAnimationData.containsValue(layer)) {
         boolean isFirstPersonModelLoaded = ModList.get().isLoaded("firstpersonmod");
         PlayerAnimationController controller = new PlayerAnimationController(player, (controllerIn, state, setter) -> PlayState.STOP);
         controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
         controller.setFirstPersonConfiguration(
            new FirstPersonConfiguration()
               .setShowRightArm(!isFirstPersonModelLoaded && CSConfigManager.CLIENT.showRightArmOnAnimate.get())
               .setShowRightItem(!isFirstPersonModelLoaded)
               .setShowLeftArm(!isFirstPersonModelLoaded && CSConfigManager.CLIENT.showLeftArmOnAnimate.get())
               .setShowLeftItem(!isFirstPersonModelLoaded)
         );
         controller.triggerAnimation(animation);
         layer.setAnimation(controller);
      }
   }
}
