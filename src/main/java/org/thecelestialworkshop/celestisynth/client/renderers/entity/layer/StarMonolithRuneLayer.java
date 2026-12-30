package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import org.thecelestialworkshop.celestisynth.util.Color;

/** Draws the monolith's rune texture on top of it, pulsing; hidden while it dies. */
public class StarMonolithRuneLayer extends GeoRenderLayer<StarMonolith, Void, LivingEntityRenderState> {
   private static final DataTicket<Identifier> RUNE_TEXTURE = DataTicket.create("celestisynth:monolith_rune", Identifier.class);
   private static final DataTicket<Float> RUNE_ALPHA = DataTicket.create("celestisynth:monolith_rune_alpha", Float.class);

   public StarMonolithRuneLayer(GeoRenderer<StarMonolith, Void, LivingEntityRenderState> entityRendererIn) {
      super(entityRendererIn);
   }

   @Override
   public void addRenderData(StarMonolith animatable, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
      Identifier runeTexture = animatable.getRune().runeTexture;
      if (runeTexture != null) {
         renderState.addGeckolibData(RUNE_TEXTURE, runeTexture);
         renderState.addGeckolibData(RUNE_ALPHA, animatable.isDeadOrDying() ? 0.0F : 0.5F + Mth.sin(animatable.tickCount * 0.25F) * 0.5F);
      } else {
         renderState.getDataMap().remove(RUNE_TEXTURE);
      }
   }

   @Override
   public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      Identifier runeTexture = renderPassInfo.renderState().getGeckolibData(RUNE_TEXTURE);
      if (runeTexture != null) {
         float alpha = renderPassInfo.renderState().getOrDefaultGeckolibData(RUNE_ALPHA, 1.0F);
         GeoLayerSubmit.resubmit(
            this.renderer,
            renderPassInfo,
            renderTasks,
            1,
            RenderTypes.entityTranslucentEmissive(runeTexture),
            Color.ofRGBA(alpha, alpha, alpha, 1.0F).argbInt(),
            15728880,
            OverlayTexture.NO_OVERLAY
         );
      }
   }
}
