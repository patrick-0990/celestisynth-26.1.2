package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.util.Color;

/**
 * Tints GeckoLib entities blue while they are Frostbound. Added to every GeckoLib entity renderer through
 * {@code CompileEntityRenderLayersEvent}.
 */
public class FrostboundGeoLayer<T extends Entity & GeoAnimatable, R extends EntityRenderState & GeoRenderState> extends GeoRenderLayer<T, Void, R> {
   private static final DataTicket<Boolean> FROSTBOUND = DataTicket.create("celestisynth:frostbound", Boolean.class);

   public FrostboundGeoLayer(GeoRenderer<T, Void, R> renderer) {
      super(renderer);
   }

   @Override
   public void addRenderData(T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
      boolean frostbound = animatable instanceof LivingEntity living
         && CSEntityCapabilityProvider.get(living).map(data -> data.getFrostbound() > 0).orElse(false);
      renderState.addGeckolibData(FROSTBOUND, frostbound);
   }

   @Override
   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      if (renderPassInfo.willRender() && renderPassInfo.renderState().getOrDefaultGeckolibData(FROSTBOUND, false)) {
         GeoLayerSubmit.resubmit(
            this.renderer,
            renderPassInfo,
            renderTasks,
            1,
            RenderTypes.eyes(this.getTextureResource(renderPassInfo.renderState())),
            Color.ofRGBA(0.0F, 0.3F, 1.0F, 1.0F).argbInt(),
            null,
            null
         );
      }
   }
}
