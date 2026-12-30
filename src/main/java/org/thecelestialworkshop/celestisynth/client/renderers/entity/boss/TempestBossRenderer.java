package org.thecelestialworkshop.celestisynth.client.renderers.entity.boss;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.boss.TempestBossModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.GeoLayerSubmit;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;

public class TempestBossRenderer extends GeoEntityRenderer<TempestBoss, LivingEntityRenderState> {
   public static final Identifier GLOW_LAYER = Celestisynth.prefix("textures/entity/tempestboss/tempest_glow.png");

   public TempestBossRenderer(Context renderManager) {
      super(renderManager, new TempestBossModel());
      // 1.21.1 drew the glow texture per bone in renderRecursively; a layer draws it over the whole model.
      this.withRenderLayer(new GeoRenderLayer<>(this) {
         @Override
         public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
            if (renderPassInfo.willRender()) {
               GeoLayerSubmit.resubmit(this.renderer, renderPassInfo, renderTasks, 1, RenderTypes.eyes(GLOW_LAYER), null, null, null);
            }
         }
      });
   }
}
