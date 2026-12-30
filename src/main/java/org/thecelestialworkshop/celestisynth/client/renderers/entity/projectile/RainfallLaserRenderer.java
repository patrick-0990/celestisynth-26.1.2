package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.RainfallLaserModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.state.CSProjectileRenderState;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.util.Color;

public class RainfallLaserRenderer extends EntityRenderer<RainfallArrow, CSProjectileRenderState> {
   private static final Identifier ARROW_TEXTURE = Celestisynth.prefix("textures/entity/projectile/rainfall_arrow.png");
   private final RainfallLaserModel model;

   public RainfallLaserRenderer(Context context) {
      super(context);
      this.model = new RainfallLaserModel(context.bakeLayer(RainfallLaserModel.LAYER_LOCATION));
   }

   @Override
   public boolean shouldRender(RainfallArrow pLivingEntity, Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
      return true;
   }

   @Override
   public CSProjectileRenderState createRenderState() {
      return new CSProjectileRenderState();
   }

   @Override
   public void extractRenderState(RainfallArrow entity, CSProjectileRenderState state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      // 1.21.1 used the current rotation without interpolation.
      state.yRot = entity.getYRot();
      state.xRot = entity.getXRot();
      state.variant = entity.isImbueQuasar();
   }

   @Override
   public void submit(CSProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      float extension = 5.0F;
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
      poseStack.translate(0.0F, -extension * 4.0F, 0.0F);
      float scale = 0.5F;
      poseStack.pushPose();
      poseStack.scale(scale, scale + extension, scale);
      submitNodeCollector.order(0)
         .submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.eyes(ARROW_TEXTURE), 15728880, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.scale(scale + 0.25F, scale + extension, scale + 0.25F);
      int color = state.variant ? Color.ofRGBA(0.0F, 0.3F, 1.0F, 1.0F).argbInt() : Color.ofRGBA(1.0F, 1.0F, 0.0F, 1.0F).argbInt();
      submitNodeCollector.order(1)
         .submitModel(
            this.model, Unit.INSTANCE, poseStack, RenderTypes.eyes(ARROW_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor, null
         );
      poseStack.popPose();
      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, camera);
   }

   @Override
   protected int getSkyLightLevel(RainfallArrow pEntity, BlockPos pPos) {
      return 15;
   }

   @Override
   protected int getBlockLightLevel(RainfallArrow pEntity, BlockPos pPos) {
      return 15;
   }
}
