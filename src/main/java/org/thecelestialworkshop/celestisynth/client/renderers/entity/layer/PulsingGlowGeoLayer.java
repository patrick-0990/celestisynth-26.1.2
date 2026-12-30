package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.thecelestialworkshop.celestisynth.util.Color;

/**
 * Renders the model again with a glow texture whose brightness pulses with the client player's tick count.
 * Used by the Starlit Factory block and item (1.21.1 did this in {@code renderRecursively}).
 */
public class PulsingGlowGeoLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {
   private final Identifier glowTexture;
   private final float pulseSpeed;

   public PulsingGlowGeoLayer(GeoRenderer<T, O, R> renderer, Identifier glowTexture, float pulseSpeed) {
      super(renderer);
      this.glowTexture = glowTexture;
      this.pulseSpeed = pulseSpeed;
   }

   @Override
   protected Identifier getTextureResource(R renderState) {
      return this.glowTexture;
   }

   @Override
   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      if (!renderPassInfo.willRender() || Minecraft.getInstance().player == null) {
         return;
      }

      R renderState = renderPassInfo.renderState();
      int renderColor = renderPassInfo.renderColor();
      float brightness = 0.6F + Mth.sin(Minecraft.getInstance().player.tickCount * this.pulseSpeed) * 0.4F;
      renderState.addGeckolibData(DataTickets.RENDER_COLOR, Color.ofRGBA(brightness, brightness, brightness, 1.0F).argbInt());
      this.renderer.submitRenderTasks(renderPassInfo, renderTasks.order(1), RenderTypes.eyes(this.glowTexture));
      renderState.addGeckolibData(DataTickets.RENDER_COLOR, renderColor);
   }
}
