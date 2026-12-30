package org.thecelestialworkshop.celestisynth.api.item;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public class CSWeaponArmPoses {
   public static final EnumProxy<ArmPose> SOLARIS_PROXY = new EnumProxy(ArmPose.class, new Object[]{false, (IArmPoseTransformer)(model, entity, arm) -> {
      float rotation = (entity.isSprinting() ? 20 : 0) + Mth.sin(entity.tickCount / 10.0F) * 5.0F;
      float running = entity.isSprinting() ? 40.0F + Mth.cos(entity.tickCount / 4.0F) * 5.0F : 0.0F;
      if (arm == HumanoidArm.RIGHT) {
         model.rightArm.zRot = (float)Math.toRadians(15.0F + rotation);
         model.rightArm.xRot = (float)Math.toRadians(30.0F + running);
      } else {
         model.leftArm.zRot = -((float)Math.toRadians(15.0F + rotation));
         model.leftArm.xRot = (float)Math.toRadians(30.0F + running);
      }
   }});
   public static final EnumProxy<ArmPose> CRESCENTIA_PROXY = new EnumProxy(ArmPose.class, new Object[]{false, (IArmPoseTransformer)(model, entity, arm) -> {
      float rotation = (entity.isSprinting() ? 30 : -10) + Mth.sin(entity.tickCount / 22.5F) * 10.0F;
      float running = entity.isSprinting() ? 40.0F + Mth.cos(entity.tickCount / 8.0F) * 5.0F : 0.0F;
      if (arm == HumanoidArm.RIGHT) {
         model.rightArm.zRot = (float)Math.toRadians(30.0F + rotation);
         model.rightArm.xRot = (float)Math.toRadians(30.0F + running);
      } else {
         model.leftArm.zRot = -((float)Math.toRadians(30.0F + rotation));
         model.leftArm.xRot = (float)Math.toRadians(30.0F + running);
      }
   }});

   public static ArmPose solaris() {
      return (ArmPose)SOLARIS_PROXY.getValue();
   }

   public static ArmPose crescentia() {
      return (ArmPose)CRESCENTIA_PROXY.getValue();
   }
}
