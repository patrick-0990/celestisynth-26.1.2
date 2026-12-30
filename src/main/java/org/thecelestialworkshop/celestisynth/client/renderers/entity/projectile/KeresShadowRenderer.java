package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresShadow;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

/** Draws a Keres in shadow form (black, see CSGeoWeaponRenderer#getRenderColor) flying along the shadow's path. */
public class KeresShadowRenderer extends EntityRenderer<KeresShadow, KeresShadowRenderer.State> {
   private final ItemModelResolver itemModelResolver;

   public KeresShadowRenderer(Context pContext) {
      super(pContext);
      this.itemModelResolver = pContext.getItemModelResolver();
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(KeresShadow entity, State state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.yRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
      state.xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      ItemStack item = new ItemStack(CSItems.KERES.get());
      StackTagUtil.root(item).putBoolean("shadow", true);
      this.itemModelResolver.updateForNonLiving(state.item, item, ItemDisplayContext.GROUND, entity);
   }

   @Override
   public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      poseStack.pushPose();
      poseStack.scale(2.5F, 2.5F, 2.5F);
      poseStack.translate(0.0, 0.33, 0.0);
      poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot - 90.0F));
      state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, camera);
   }

   public static class State extends EntityRenderState {
      public final ItemStackRenderState item = new ItemStackRenderState();
      public float yRot;
      public float xRot;
   }
}
