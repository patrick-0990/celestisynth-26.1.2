package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;

/**
 * Re-submits a GeckoLib model with another render type and, optionally, another colour, light or overlay.
 *
 * <p>1.21.1 layers called {@code reRender}/{@code actuallyRender} with these values as arguments. In GeckoLib 5 the
 * model reads them from the render state, so they are swapped in for the submission and restored right after.
 */
public final class GeoLayerSubmit {
   private GeoLayerSubmit() {
   }

   public static <R extends GeoRenderState> void resubmit(
      GeoRenderer<?, ?, R> renderer,
      RenderPassInfo<R> renderPassInfo,
      SubmitNodeCollector renderTasks,
      int order,
      RenderType renderType,
      @Nullable Integer color,
      @Nullable Integer packedLight,
      @Nullable Integer packedOverlay
   ) {
      R renderState = renderPassInfo.renderState();
      Integer oldColor = renderState.getGeckolibData(DataTickets.RENDER_COLOR);
      Integer oldLight = renderState.getGeckolibData(DataTickets.PACKED_LIGHT);
      Integer oldOverlay = renderState.getGeckolibData(DataTickets.PACKED_OVERLAY);
      if (color != null) {
         renderState.addGeckolibData(DataTickets.RENDER_COLOR, color);
      }

      if (packedLight != null) {
         renderState.addGeckolibData(DataTickets.PACKED_LIGHT, packedLight);
      }

      if (packedOverlay != null) {
         renderState.addGeckolibData(DataTickets.PACKED_OVERLAY, packedOverlay);
      }

      renderer.submitRenderTasks(renderPassInfo, renderTasks.order(order), renderType);
      restore(renderState, DataTickets.RENDER_COLOR, oldColor);
      restore(renderState, DataTickets.PACKED_LIGHT, oldLight);
      restore(renderState, DataTickets.PACKED_OVERLAY, oldOverlay);
   }

   private static void restore(GeoRenderState renderState, DataTicket<Integer> ticket, @Nullable Integer value) {
      if (value != null) {
         renderState.addGeckolibData(ticket, value);
      } else {
         renderState.getDataMap().remove(ticket);
      }
   }
}
