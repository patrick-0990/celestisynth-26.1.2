package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.misc.CSEffectEntityModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.SilencedRotationProjectileRenderer;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualSpecialProperties;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.util.Color;

public class CSEffectEntityRenderer extends SilencedRotationProjectileRenderer<CSEffectEntity> {
   private static final DataTicket<Matrix4f> EFFECT_POSE = DataTicket.create("celestisynth:effect_pose", Matrix4f.class);
   private static final DataTicket<Float> EFFECT_SCALE = DataTicket.create("celestisynth:effect_scale", Float.class);

   public CSEffectEntityRenderer(Context renderManager) {
      super(renderManager, new CSEffectEntityModel());
   }

   /**
    * The rotations 1.21.1 applied in preRender, computed while the entity is still available. GeckoLib 5 only keeps
    * the render state, so they are stored as one matrix and applied in {@link #preRenderPass}.
    */
   @Override
   public void addRenderData(CSEffectEntity animatable, @Nullable Void relatedObject, EntityRenderState renderState, float partialTick) {
      PoseStack effectPose = new PoseStack();
      // GeckoLib 4's applyRotations for a non-living entity, with the yaw used by the old preRender.
      float lerpBodyRot = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot()) - 165.0F;
      effectPose.mulPose(Axis.YP.rotationDegrees(180.0F - lerpBodyRot));
      if (animatable.getVisualType().isRotateRandomly() && !animatable.getVisualType().hasSpecialProperties()) {
         effectPose.mulPose(Axis.XP.rotationDegrees(animatable.getRotationX()));
         effectPose.mulPose(Axis.ZP.rotationDegrees(animatable.getRotationZ()));
      }

      CSVisualSpecialProperties.set(animatable, effectPose, partialTick);
      renderState.addGeckolibData(EFFECT_POSE, new Matrix4f(effectPose.last().pose()));
      renderState.addGeckolibData(EFFECT_SCALE, (float)animatable.getVisualType().getScale());
   }

   @Override
   public void preRenderPass(RenderPassInfo<EntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      super.preRenderPass(renderPassInfo, renderTasks);
      Matrix4f effectPose = renderPassInfo.renderState().getGeckolibData(EFFECT_POSE);
      if (effectPose != null) {
         renderPassInfo.poseStack().mulPose(effectPose);
      }
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<EntityRenderState> renderPassInfo, float widthScale, float heightScale) {
      float f = renderPassInfo.renderState().getOrDefaultGeckolibData(EFFECT_SCALE, 1.0F);
      super.scaleModelForRender(renderPassInfo, widthScale * f, heightScale * f);
   }

   @Override
   public @Nullable RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
      return RenderTypes.entityTranslucent(texture, false);
   }

   // Effects can be much larger than their hitbox (1.21.1 set noCulling on the entity type).
   @Override
   protected boolean affectedByCulling(CSEffectEntity entity) {
      return false;
   }

   @Override
   protected int getBlockLightLevel(CSEffectEntity entity, BlockPos pos) {
      return 15;
   }

   @Override
   protected int getSkyLightLevel(CSEffectEntity entity, BlockPos pos) {
      return 15;
   }

   @Override
   public int getRenderColor(CSEffectEntity animatable, @Nullable Void relatedObject, float partialTick) {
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

      return Color.ofRGBA(1.0F, 1.0F, 1.0F, shouldHideAtFirstPerson ? 0.0F : decreasingAlpha).argbInt();
   }
}
