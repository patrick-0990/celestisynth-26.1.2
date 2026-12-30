package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.SimpleGeoModel;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresRend;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

public class KeresRendRenderer extends GeoEntityRenderer<KeresRend> {
   public KeresRendRenderer(Context renderManager) {
      super(renderManager, new SimpleGeoModel("keres_rend", "projectile/"));
   }

   public RenderType getRenderType(KeresRend animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(texture);
   }

   protected int getBlockLightLevel(KeresRend pEntity, BlockPos pPos) {
      return 15;
   }

   protected int getSkyLightLevel(KeresRend pEntity, BlockPos pPos) {
      return 15;
   }

   public Color getRenderColor(KeresRend animatable, float partialTick, int packedLight) {
      return Color.ofRGBA(1.0F, 1.0F, 1.0F, ((Double)CSConfigManager.CLIENT.keresOpacity.get()).floatValue());
   }

   public void render(KeresRend entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.scale(2.0F, 2.0F, 2.0F);
      poseStack.translate(0.0, 1.5, 0.0);
      poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot())));
      poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
