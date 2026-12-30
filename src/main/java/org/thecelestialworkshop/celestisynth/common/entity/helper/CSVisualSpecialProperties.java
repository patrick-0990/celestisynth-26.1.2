package org.thecelestialworkshop.celestisynth.common.entity.helper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class CSVisualSpecialProperties {
   public static void set(
      CSEffectEntity animatable,
      PoseStack poseStack,
      float partialTick,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      float lerpBodyRot = Mth.rotLerp(partialTick, animatable.xRotO, animatable.getXRot()) - 165.0F;
      List<CSVisualType> z0 = new ArrayList();
      z0.add((CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE.get());
      z0.add((CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE_INVERTED.get());
      z0.add((CSVisualType)CSVisualTypes.CRESCENTIA_THROW.get());
      z0.add((CSVisualType)CSVisualTypes.CRESCENTIA_THROW_INVERTED.get());
      z0.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH.get());
      z0.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH_INVERTED.get());
      z0.add((CSVisualType)CSVisualTypes.FROSTBOUND_SLASH.get());
      z0.add((CSVisualType)CSVisualTypes.FROSTBOUND_SLASH_INVERTED.get());
      if (z0.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.ZP.rotationDegrees(animatable.getRotationZ() / 360.0F * 45.0F - 22.5F));
      }

      List<CSVisualType> x2 = new ArrayList();
      x2.add((CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE.get());
      x2.add((CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE_INVERTED.get());
      x2.add((CSVisualType)CSVisualTypes.CRESCENTIA_THROW.get());
      x2.add((CSVisualType)CSVisualTypes.CRESCENTIA_THROW_INVERTED.get());
      x2.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH.get());
      x2.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_SLASH_INVERTED.get());
      x2.add((CSVisualType)CSVisualTypes.AQUAFLORA_STAB.get());
      x2.add((CSVisualType)CSVisualTypes.AQUAFLORA_SLICE.get());
      x2.add((CSVisualType)CSVisualTypes.AQUAFLORA_SLICE_INVERTED.get());
      x2.add((CSVisualType)CSVisualTypes.FROSTBOUND_SLASH.get());
      x2.add((CSVisualType)CSVisualTypes.FROSTBOUND_SLASH_INVERTED.get());
      if (x2.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.YP.rotationDegrees(-180.0F));
      }

      List<CSVisualType> x0 = new ArrayList();
      x0.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_WHEEL_IMPACT.get());
      x0.add((CSVisualType)CSVisualTypes.AQUAFLORA_PIERCE_START.get());
      if (x0.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F + lerpBodyRot));
      }

      List<CSVisualType> x3 = new ArrayList();
      x3.add((CSVisualType)CSVisualTypes.AQUAFLORA_STAB.get());
      if (x3.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F - lerpBodyRot));
      }

      List<CSVisualType> x1 = new ArrayList();
      x1.add((CSVisualType)CSVisualTypes.RAINFALL_SHOOT.get());
      if (x1.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F + lerpBodyRot - 15.0F));
      }

      List<CSVisualType> x4 = new ArrayList();
      x4.add((CSVisualType)CSVisualTypes.BREEZEBREAKER_WHEEL.get());
      if (x4.contains(animatable.getVisualType())) {
         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      }
   }
}
