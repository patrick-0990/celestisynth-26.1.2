package org.thecelestialworkshop.celestisynth.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.state.CSRenderData;

/** Frostbound entities: cutout layers (outer skins, armor-like overlays) also get the glowing copy. */
@Mixin(RenderLayer.class)
public class RenderLayerMixin {
   @Inject(method = "renderColoredCutoutModel", at = @At("TAIL"))
   private static <S extends LivingEntityRenderState> void celestisynth$submitFrostbound(
      Model<? super S> model,
      Identifier texture,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      S state,
      int color,
      int order,
      CallbackInfo ci
   ) {
      if (CSRenderData.has(state, CSRenderData.FROSTBOUND)) {
         submitNodeCollector.order(order)
            .submitModel(
               model,
               state,
               poseStack,
               RenderTypes.eyes(texture),
               lightCoords,
               LivingEntityRenderer.getOverlayCoords(state, 0.0F),
               -1,
               null,
               state.outlineColor,
               null
            );
      }
   }
}
