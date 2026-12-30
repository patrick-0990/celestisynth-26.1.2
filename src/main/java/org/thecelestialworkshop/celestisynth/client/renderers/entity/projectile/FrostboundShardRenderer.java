package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.FrostboundShardModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.state.CSProjectileRenderState;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.FrostboundShard;

public class FrostboundShardRenderer extends EntityRenderer<FrostboundShard, CSProjectileRenderState> {
   private static final Identifier TEXTURE = Celestisynth.prefix("textures/entity/projectile/frostbound_shard.png");
   private final FrostboundShardModel model;

   public FrostboundShardRenderer(Context pContext) {
      super(pContext);
      this.model = new FrostboundShardModel(pContext.bakeLayer(FrostboundShardModel.LAYER_LOCATION));
   }

   @Override
   public CSProjectileRenderState createRenderState() {
      return new CSProjectileRenderState();
   }

   @Override
   public void extractRenderState(FrostboundShard entity, CSProjectileRenderState state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.yRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
      state.xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
   }

   @Override
   public void submit(CSProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      poseStack.pushPose();
      poseStack.translate(0.0F, 1.0F, 0.0F);
      poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
      submitNodeCollector.submitModel(
         this.model, Unit.INSTANCE, poseStack, RenderTypes.entityTranslucent(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null
      );
      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, camera);
   }
}
