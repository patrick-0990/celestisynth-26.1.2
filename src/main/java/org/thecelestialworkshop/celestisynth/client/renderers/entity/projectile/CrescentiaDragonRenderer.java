package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.SimpleGeoModel;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.CrescentiaDragon;

public class CrescentiaDragonRenderer extends SilencedRotationProjectileRenderer<CrescentiaDragon> {
   public CrescentiaDragonRenderer(Context renderManager) {
      super(renderManager, new SimpleGeoModel<>("crescentia_dragon", "projectile/"));
   }

   @Override
   public @Nullable RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
      return RenderTypes.entityTranslucent(texture);
   }

   // The dragon is much larger than its hitbox (1.21.1 set noCulling on the entity type).
   @Override
   protected boolean affectedByCulling(CrescentiaDragon entity) {
      return false;
   }

   @Override
   public void submit(EntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState) {
      poseStack.pushPose();
      poseStack.scale(2.0F, 2.0F, 2.0F);
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw(renderState)));
      poseStack.mulPose(Axis.XP.rotationDegrees(-pitch(renderState)));
      super.submit(renderState, poseStack, renderTasks, cameraState);
      poseStack.popPose();
   }
}
