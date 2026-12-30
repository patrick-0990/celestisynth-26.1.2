package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.SolarisBombModel;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.SolarisBomb;

public class SolarisBombRenderer extends EntityRenderer<SolarisBomb, EntityRenderState> {
   private static final Identifier TEXTURE = Celestisynth.prefix("textures/entity/projectile/solaris_bomb.png");
   private final SolarisBombModel model;

   public SolarisBombRenderer(Context pContext) {
      super(pContext);
      this.model = new SolarisBombModel(pContext.bakeLayer(SolarisBombModel.LAYER_LOCATION));
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }

   @Override
   public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      poseStack.pushPose();
      poseStack.translate(0.0F, -1.0F, 0.0F);
      // ageInTicks includes the partial tick, so the spin is smooth (1.21.1 stepped once per tick).
      poseStack.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 32.0F));
      submitNodeCollector.submitModel(
         this.model, Unit.INSTANCE, poseStack, RenderTypes.entityTranslucent(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null
      );
      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, camera);
   }
}
