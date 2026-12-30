package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.util.Color;

/**
 * Draws the weapon a second time with a translucent emissive pass (the "celestial glow"), then the enchantment glint
 * when the stack is enchanted.
 */
public class CSGeoWeaponLayer<T extends Item & CSGeoItem> extends GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState> {
   private static final int EMISSIVE_COLOR = Color.ofRGBA(1.0F, 1.0F, 1.0F, 0.5F).argbInt();

   public CSGeoWeaponLayer(GeoItemRenderer<T> renderer) {
      super(renderer);
   }

   protected RenderType getRenderTypeEyes(GeoRenderState renderState) {
      return RenderTypes.entityTranslucentEmissive(this.getTextureResource(renderState));
   }

   protected RenderType getRenderTypeGlint() {
      return RenderTypes.entityGlint();
   }

   @Override
   public void submitRenderTask(RenderPassInfo<GeoRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      if (!renderPassInfo.willRender()) {
         return;
      }

      GeoRenderState renderState = renderPassInfo.renderState();
      int renderColor = renderPassInfo.renderColor();
      renderState.addGeckolibData(DataTickets.RENDER_COLOR, EMISSIVE_COLOR);
      this.renderer.submitRenderTasks(renderPassInfo, renderTasks.order(1), this.getRenderTypeEyes(renderState));
      if (renderState.getOrDefaultGeckolibData(DataTickets.IS_ENCHANTED, false)) {
         renderState.addGeckolibData(DataTickets.RENDER_COLOR, Color.WHITE.argbInt());
         this.renderer.submitRenderTasks(renderPassInfo, renderTasks.order(2), this.getRenderTypeGlint());
      }

      renderState.addGeckolibData(DataTickets.RENDER_COLOR, renderColor);
   }
}
