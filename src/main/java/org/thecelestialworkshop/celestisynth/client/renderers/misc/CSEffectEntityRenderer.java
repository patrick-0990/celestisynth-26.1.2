package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.misc.CSEffectEntityModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.SilencedRotationProjectileRenderer;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualSpecialProperties;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.util.Color;

public class CSEffectEntityRenderer extends SilencedRotationProjectileRenderer<CSEffectEntity> {
   public CSEffectEntityRenderer(Context renderManager) {
      super(renderManager, new CSEffectEntityModel());
   }

   public void preRender(
      PoseStack poseStack,
      CSEffectEntity animatable,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      float lerpBodyRot = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot()) - 165.0F;
      float ageInTicks = animatable.tickCount + partialTick;
      this.applyRotations(animatable, poseStack, ageInTicks, lerpBodyRot, partialTick);
      if (animatable.getVisualType().isRotateRandomly() && !animatable.getVisualType().hasSpecialProperties()) {
         poseStack.mulPose(Axis.XP.rotationDegrees(animatable.getRotationX()));
         poseStack.mulPose(Axis.ZP.rotationDegrees(animatable.getRotationZ()));
      }

      CSVisualSpecialProperties.set(animatable, poseStack, partialTick, bufferSource, buffer, packedLight, packedOverlay, colour);
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
   }

   public void renderFinal(
      PoseStack poseStack,
      CSEffectEntity animatable,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour);
      super.renderFinal(
         poseStack,
         animatable,
         model,
         bufferSource,
         bufferSource.getBuffer(RenderType.entityTranslucentEmissive(this.getTextureLocation(animatable))),
         partialTick,
         packedLight,
         packedOverlay,
         colour
      );
   }

   public void scaleModelForRender(
      float widthScale,
      float heightScale,
      PoseStack poseStack,
      CSEffectEntity animatable,
      BakedGeoModel model,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      float f = (float)animatable.getVisualType().getScale();
      super.scaleModelForRender(widthScale * f, heightScale * f, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
   }

   public RenderType getRenderType(CSEffectEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(texture, false);
   }

   protected int getBlockLightLevel(CSEffectEntity p_114496_, BlockPos p_114497_) {
      return 15;
   }

   protected int getSkyLightLevel(CSEffectEntity p_114509_, BlockPos p_114510_) {
      return 15;
   }

   public Color getRenderColor(CSEffectEntity animatable, float partialTick, int packedLight) {
      Minecraft mc = Minecraft.getInstance();
      float decreasingAlpha = 1.0F;
      boolean shouldHideAtFirstPerson = false;
      if (animatable.getVisualType().isFadeOut()) {
         int lifespan = animatable.getVisualType().getAnimation().getLifespan();
         decreasingAlpha = 1.0F - (float)animatable.tickCount / lifespan;
      }

      if (!(Boolean)CSConfigManager.CLIENT.visibilityOnFirstPerson.get()
         && mc.level != null
         && animatable.getOwnerUuid() != null
         && mc.player != null
         && mc.options.getCameraType().isFirstPerson()
         && animatable.getOwnerUuid() == mc.player.getUUID()) {
         shouldHideAtFirstPerson = true;
      }

      return Color.ofRGBA(1.0F, 1.0F, 1.0F, shouldHideAtFirstPerson ? 0.0F : decreasingAlpha);
   }
}
