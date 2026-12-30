package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.RainfallLaserModel;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import software.bernie.geckolib.util.Color;

public class RainfallLaserRenderer extends EntityRenderer<RainfallArrow> {
   private static final ResourceLocation ARROW_TEXTURE = Celestisynth.prefix("textures/entity/projectile/rainfall_arrow.png");
   private final RainfallLaserModel<RainfallArrow> model;

   public RainfallLaserRenderer(Context context) {
      super(context);
      this.model = new RainfallLaserModel(context.bakeLayer(RainfallLaserModel.LAYER_LOCATION));
   }

   public boolean shouldRender(RainfallArrow pLivingEntity, Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
      return true;
   }

   public void render(RainfallArrow entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {
      float extension = 5.0F;
      poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getXRot() + 90.0F));
      poseStack.translate(0.0F, -extension * 4.0F, 0.0F);
      float scale = 0.5F;
      poseStack.pushPose();
      poseStack.scale(scale, scale + extension, scale);
      VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(ARROW_TEXTURE));
      this.model.renderToBuffer(poseStack, consumer, 15728880, OverlayTexture.NO_OVERLAY, -1);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.scale(scale + 0.25F, scale + extension, scale + 0.25F);
      VertexConsumer consumer1 = buffer.getBuffer(RenderType.eyes(ARROW_TEXTURE));
      this.model
         .renderToBuffer(
            poseStack,
            consumer1,
            light,
            OverlayTexture.NO_OVERLAY,
            entity.isImbueQuasar() ? Color.ofRGBA(0.0F, 0.3F, 1.0F, 1.0F).argbInt() : Color.ofRGBA(1.0F, 1.0F, 0.0F, 1.0F).argbInt()
         );
      poseStack.popPose();
      super.render(entity, yaw, partialTicks, poseStack, buffer, light);
   }

   protected int getSkyLightLevel(RainfallArrow pEntity, BlockPos pPos) {
      return 15;
   }

   protected int getBlockLightLevel(RainfallArrow pEntity, BlockPos pPos) {
      return 15;
   }

   public ResourceLocation getTextureLocation(RainfallArrow entity) {
      return ARROW_TEXTURE;
   }
}
