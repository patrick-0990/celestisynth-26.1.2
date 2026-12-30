package org.thecelestialworkshop.celestisynth.api.animation.player;

import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.animation.layered.ModifierLayer;
import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier;
import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier.PartModifier;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import com.zigythebird.playeranimcore.math.Vec3f;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;

public class CSAnimator {
   public static final Map<Avatar, ModifierLayer<IAnimation>> animationData = new IdentityHashMap<>();
   public static final Map<Avatar, ModifierLayer<IAnimation>> otherAnimationData = new IdentityHashMap<>();
   public static final Map<Avatar, ModifierLayer<IAnimation>> mirroredAnimationData = new IdentityHashMap<>();

   public static void registerAnimationLayer(FMLClientSetupEvent event) {
      PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register(CSAnimator::registerPlayerAnimation);
   }

   public static void registerPlayerAnimation(Avatar player, AvatarAnimManager stack) {
      ModifierLayer<IAnimation> layer = new ModifierLayer<>();
      layer.addModifier(new AdjustmentModifier((String partName, AnimationData data) -> {
         boolean firstPersonPass = data != null && data.isFirstPersonPass();
         float xRotMod = 0.0F;
         float yRotMod = 0.0F;
         float zRotMod = 0.0F;
         float xMod = 0.0F;
         float yMod = 0.0F;
         float zMod = 0.0F;
         if (player.getUseItem().getItem() instanceof RainfallSerenityItem) {
            boolean checkHand = player.getUsedItemHand() == InteractionHand.MAIN_HAND;
            float f0 = (float)Math.toRadians(player.getXRot()) * 1.75F;
            float f1 = (float)Math.toRadians(player.getXRot()) * 9.0F;
            float rSplit0 = rotationSplit(player.getXRot(), f0, f1);
            if (checkHand) {
               switch (partName) {
                  case "left_arm":
                     xRotMod = (float)Math.toRadians(player.getXRot()) / 6.0F;
                     if (firstPersonPass) {
                        xMod = rSplit0;
                     }
                     break;
                  case "right_arm":
                     zRotMod = (float)(-Math.toRadians(player.getXRot()));
                     if (firstPersonPass) {
                        xMod = rSplit0;
                     }
                     break;
                  case "head":
                     xRotMod = (float)Math.toRadians(player.getXRot());
                     break;
                  default:
                     return Optional.empty();
               }
            } else {
               switch (partName) {
                  case "right_arm":
                     xRotMod = (float)(-Math.toRadians(player.getXRot())) / 6.0F;
                     if (firstPersonPass) {
                        xMod = -rSplit0;
                     }
                     break;
                  case "left_arm":
                     zRotMod = (float)Math.toRadians(player.getXRot());
                     if (firstPersonPass) {
                        xMod = -rSplit0;
                     }
                     break;
                  case "head":
                     xRotMod = (float)Math.toRadians(player.getXRot());
                     break;
                  default:
                     return Optional.empty();
               }
            }
         }

         if (player.isCrouching()) {
            if (partName.equals("right_arm") || partName.equals("left_arm")) {
               yMod += 3.0F;
            }

            if (partName.equals("head")) {
               yMod += 3.0F;
            }
         }

         return Optional.of(new PartModifier(new Vec3f(xRotMod, yRotMod, zRotMod), new Vec3f(xMod, yMod, zMod)));
      }), 0);
      stack.addAnimLayer(6900, layer);
      animationData.put(player, layer);
      ModifierLayer<IAnimation> layerOther = new ModifierLayer<>();
      stack.addAnimLayer(1, layerOther);
      otherAnimationData.put(player, layerOther);
      ModifierLayer<IAnimation> layerMirrored = new ModifierLayer<>();
      layerMirrored.addModifier(new MirrorModifier(), 0);
      layer.addModifier(new AdjustmentModifier(partName -> {
         float xRotMod = 0.0F;
         float yRotMod = 0.0F;
         float zRotMod = 0.0F;
         float xMod = 0.0F;
         float yMod = 0.0F;
         float zMod = 0.0F;
         if (player.isCrouching()) {
            if (partName.equals("right_arm") || partName.equals("left_arm")) {
               yMod -= 3.0F;
            }

            if (partName.equals("head")) {
               yMod -= 3.0F;
            }
         }

         return Optional.of(new PartModifier(new Vec3f(xRotMod, yRotMod, zRotMod), new Vec3f(xMod, yMod, zMod)));
      }), 1);
      stack.addAnimLayer(6899, layerMirrored);
      mirroredAnimationData.put(player, layerMirrored);
   }

   public static float rotationSplit(float faceRotation, float faceUpValue, float faceDownValue) {
      if (faceRotation < 0.0F) {
         return faceUpValue;
      } else {
         return faceRotation > 0.0F ? faceDownValue : 0.0F;
      }
   }
}
