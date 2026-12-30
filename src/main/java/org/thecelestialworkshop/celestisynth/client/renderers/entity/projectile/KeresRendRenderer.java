package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.SimpleGeoModel;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresRend;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.util.Color;

public class KeresRendRenderer extends SilencedRotationProjectileRenderer<KeresRend> {
   public KeresRendRenderer(Context renderManager) {
      super(renderManager, new SimpleGeoModel<>("keres_rend", "projectile/"));
   }

   @Override
   public @Nullable RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }

   @Override
   protected int getBlockLightLevel(KeresRend pEntity, BlockPos pPos) {
      return 15;
   }

   @Override
   protected int getSkyLightLevel(KeresRend pEntity, BlockPos pPos) {
      return 15;
   }

   @Override
   public int getRenderColor(KeresRend animatable, @Nullable Void relatedObject, float partialTick) {
      return Color.ofRGBA(1.0F, 1.0F, 1.0F, ((Double)CSConfigManager.CLIENT.keresOpacity.get()).floatValue()).argbInt();
   }

   @Override
   public void submit(EntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState) {
      poseStack.pushPose();
      poseStack.scale(2.0F, 2.0F, 2.0F);
      poseStack.translate(0.0, 1.5, 0.0);
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw(renderState)));
      poseStack.mulPose(Axis.XP.rotationDegrees(-pitch(renderState)));
      super.submit(renderState, poseStack, renderTasks, cameraState);
      poseStack.popPose();
   }
}
