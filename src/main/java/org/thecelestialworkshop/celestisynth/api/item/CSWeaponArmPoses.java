package org.thecelestialworkshop.celestisynth.api.item;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.thecelestialworkshop.celestisynth.Celestisynth;

/**
 * Third-person arm poses used while holding Solaris and Crescentia.
 *
 * <p>Since 1.21.2 arm poses receive a render state instead of the entity. The render state has no sprint
 * flag, so {@link #IS_SPRINTING} carries it, filled in by {@link #onRegisterRenderStateModifiers}.
 * {@code ageInTicks} replaces {@code tickCount}: same value plus the partial tick.
 */
public class CSWeaponArmPoses {
   public static final ContextKey<Boolean> IS_SPRINTING = new ContextKey<>(Celestisynth.prefix("is_sprinting"));

   public static final EnumProxy<ArmPose> SOLARIS_PROXY = new EnumProxy<>(ArmPose.class, false, false, (IArmPoseTransformer)(model, state, arm) -> {
      boolean sprinting = isSprinting(state);
      float rotation = (sprinting ? 20 : 0) + Mth.sin(state.ageInTicks / 10.0F) * 5.0F;
      float running = sprinting ? 40.0F + Mth.cos(state.ageInTicks / 4.0F) * 5.0F : 0.0F;
      if (arm == HumanoidArm.RIGHT) {
         model.rightArm.zRot = (float)Math.toRadians(15.0F + rotation);
         model.rightArm.xRot = (float)Math.toRadians(30.0F + running);
      } else {
         model.leftArm.zRot = -((float)Math.toRadians(15.0F + rotation));
         model.leftArm.xRot = (float)Math.toRadians(30.0F + running);
      }
   });
   public static final EnumProxy<ArmPose> CRESCENTIA_PROXY = new EnumProxy<>(ArmPose.class, false, false, (IArmPoseTransformer)(model, state, arm) -> {
      boolean sprinting = isSprinting(state);
      float rotation = (sprinting ? 30 : -10) + Mth.sin(state.ageInTicks / 22.5F) * 10.0F;
      float running = sprinting ? 40.0F + Mth.cos(state.ageInTicks / 8.0F) * 5.0F : 0.0F;
      if (arm == HumanoidArm.RIGHT) {
         model.rightArm.zRot = (float)Math.toRadians(30.0F + rotation);
         model.rightArm.xRot = (float)Math.toRadians(30.0F + running);
      } else {
         model.leftArm.zRot = -((float)Math.toRadians(30.0F + rotation));
         model.leftArm.xRot = (float)Math.toRadians(30.0F + running);
      }
   });

   public static ArmPose solaris() {
      return SOLARIS_PROXY.getValue();
   }

   public static ArmPose crescentia() {
      return CRESCENTIA_PROXY.getValue();
   }

   private static boolean isSprinting(HumanoidRenderState state) {
      return Boolean.TRUE.equals(state.getRenderData(IS_SPRINTING));
   }

   @SuppressWarnings("unchecked")
   public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
      Class<? extends EntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState>> renderer =
         (Class<? extends EntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState>>)(Class<?>)LivingEntityRenderer.class;
      event.<LivingEntity, LivingEntityRenderState>registerEntityModifier(renderer, (entity, state) -> state.setRenderData(IS_SPRINTING, entity.isSprinting()));
   }
}
