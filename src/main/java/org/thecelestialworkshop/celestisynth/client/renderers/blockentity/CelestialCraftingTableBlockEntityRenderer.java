package org.thecelestialworkshop.celestisynth.client.renderers.blockentity;

import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.blockentity.CelestialCraftingTableModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.GeoLayerSubmit;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;

public class CelestialCraftingTableBlockEntityRenderer extends GeoBlockRenderer<CelestialCraftingTableBlockEntity, BlockEntityRenderState> {
   private static final Identifier GLOW_LAYER = Celestisynth.prefix("textures/block/celestial_crafting_table_glow.png");

   public CelestialCraftingTableBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
      super(context, new CelestialCraftingTableModel());
      // 1.21.1 drew the glow texture per bone in renderRecursively.
      this.withRenderLayer(new GeoRenderLayer<>(this) {
         @Override
         public void submitRenderTask(RenderPassInfo<BlockEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
            if (renderPassInfo.willRender()) {
               GeoLayerSubmit.resubmit(this.renderer, renderPassInfo, renderTasks, 1, RenderTypes.eyes(GLOW_LAYER), null, null, null);
            }
         }
      });
   }
}
