package org.thecelestialworkshop.celestisynth.client.renderers.blockentity;

import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.blockentity.StarlitFactoryModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.PulsingGlowGeoLayer;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;

public class StarlitFactoryRenderer extends GeoBlockRenderer<StarlitFactoryBlockEntity, StarlitFactoryRenderer.State> {
   private static final Identifier GLOW_LAYER = Celestisynth.prefix("textures/block/starlit_factory_glow.png");
   private final ItemModelResolver itemModelResolver;

   public StarlitFactoryRenderer(BlockEntityRendererProvider.Context context) {
      super(context, new StarlitFactoryModel());
      this.itemModelResolver = context.itemModelResolver();
      // 1.21.1 drew the glow texture per bone in renderRecursively.
      this.withRenderLayer(new PulsingGlowGeoLayer<>(this, GLOW_LAYER, 0.25F));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   /** Captures the forged item (output slot) that floats and spins above the factory. */
   @Override
   public void extractRenderState(
      StarlitFactoryBlockEntity blockEntity, State renderState, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay damageOverlayState
   ) {
      super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, damageOverlayState);
      this.itemModelResolver.updateForTopItem(renderState.output, blockEntity.getItem(7), ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
      // Follows the client player's tick count as before, now with the partial tick for a smooth spin.
      renderState.outputSpin = Minecraft.getInstance().player != null ? (Minecraft.getInstance().player.tickCount + partialTick) * 10.0F : 0.0F;
   }

   /** Was renderFinal: runs after the model's pose is popped, so it starts from the block's corner. */
   @Override
   public void postRenderPass(RenderPassInfo<State> renderPassInfo, SubmitNodeCollector renderTasks) {
      State renderState = renderPassInfo.renderState();
      if (!renderState.output.isEmpty()) {
         PoseStack poseStack = renderPassInfo.poseStack();
         poseStack.pushPose();
         poseStack.translate(0.5, 1.2, 0.45);
         poseStack.scale(0.75F, 0.75F, 0.75F);
         poseStack.mulPose(Axis.YP.rotationDegrees(renderState.outputSpin));
         renderState.output.submit(poseStack, renderTasks, 15728880, OverlayTexture.NO_OVERLAY, 0);
         poseStack.popPose();
      }
   }

   /** The model faces away from the block's FACING (1.21.1 overrode rotateBlock with facing.getOpposite()). */
   @Override
   protected void tryRotateByBlockstate(RenderPassInfo<State> renderPassInfo, PoseStack poseStack) {
      Direction facing = renderPassInfo.getOrDefaultGeckolibData(DIRECTION_FACING, Direction.NORTH);
      switch (facing.getOpposite()) {
         case SOUTH:
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            break;
         case WEST:
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            break;
         case NORTH:
            poseStack.mulPose(Axis.YP.rotationDegrees(0.0F));
            break;
         case EAST:
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
            break;
         case UP:
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            break;
         case DOWN:
            poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
      }
   }

   public static class State extends BlockEntityRenderState {
      public final ItemStackRenderState output = new ItemStackRenderState();
      public float outputSpin;
   }
}
