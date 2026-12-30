package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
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
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresSlash;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.util.Color;

public class KeresSlashRenderer extends SilencedRotationProjectileRenderer<KeresSlash> {
   private static final DataTicket<Float> ROLL = DataTicket.create("celestisynth:keres_slash_roll", Float.class);

   public KeresSlashRenderer(Context renderManager) {
      super(renderManager, new SimpleGeoModel<>("keres_slash", "projectile/"));
   }

   @Override
   public @Nullable RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }

   @Override
   protected int getBlockLightLevel(KeresSlash pEntity, BlockPos pPos) {
      return 15;
   }

   @Override
   protected int getSkyLightLevel(KeresSlash pEntity, BlockPos pPos) {
      return 15;
   }

   @Override
   public int getRenderColor(KeresSlash animatable, @Nullable Void relatedObject, float partialTick) {
      return Color.ofRGBA(1.0F, 1.0F, 1.0F, ((Double)CSConfigManager.CLIENT.keresOpacity.get()).floatValue()).argbInt();
   }

   @Override
   public void addRenderData(KeresSlash animatable, @Nullable Void relatedObject, EntityRenderState renderState, float partialTick) {
      renderState.addGeckolibData(ROLL, (float)animatable.getRoll());
   }

   @Override
   public void submit(EntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState) {
      poseStack.pushPose();
      poseStack.translate(0.0, 1.25, 0.0);
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw(renderState) - 180.0F));
      poseStack.mulPose(Axis.XP.rotationDegrees(pitch(renderState)));
      poseStack.mulPose(Axis.ZP.rotationDegrees(renderState.getOrDefaultGeckolibData(ROLL, 0.0F)));
      super.submit(renderState, poseStack, renderTasks, cameraState);
      poseStack.popPose();
   }
}
