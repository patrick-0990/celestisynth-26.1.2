package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.models.entity.RainfallTurretModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.GeoLayerSubmit;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;

public class RainfallTurretRenderer extends GeoEntityRenderer<RainfallTurret, LivingEntityRenderState> {
   private static final DataTicket<Float> X_SYNCED_ROT = DataTicket.create("celestisynth:turret_x_rot", Float.class);

   public RainfallTurretRenderer(Context renderManager) {
      super(renderManager, new RainfallTurretModel());
      // Enchanted bows give the turret the enchantment glint (1.21.1 drew it per bone in renderRecursively).
      this.withRenderLayer(new GeoRenderLayer<>(this) {
         @Override
         public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
            if (renderPassInfo.willRender() && renderPassInfo.renderState().getOrDefaultGeckolibData(DataTickets.HAS_GLINT, false)) {
               GeoLayerSubmit.resubmit(this.renderer, renderPassInfo, renderTasks, 1, RenderTypes.entityGlint(), null, null, null);
            }
         }
      });
   }

   @Override
   public void addRenderData(RainfallTurret animatable, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
      renderState.addGeckolibData(DataTickets.HAS_GLINT, animatable.createBowFromData().isEnchanted());
      renderState.addGeckolibData(X_SYNCED_ROT, animatable.getXSyncedRot());
   }

   // Was RainfallTurretModel#setCustomAnimations: the head follows the target, the subhead the synced pitch.
   @Override
   public void adjustModelBonesForRender(RenderPassInfo<LivingEntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
      LivingEntityRenderState renderState = renderPassInfo.renderState();
      snapshots.get("head").ifPresent(head -> head.setRotY((renderState.yRot - 90.0F) * (float) (Math.PI / 180.0)));
      snapshots.get("subhead")
         .ifPresent(subhead -> subhead.setRotZ(renderState.getOrDefaultGeckolibData(X_SYNCED_ROT, 0.0F) * (float) (Math.PI / 180.0)));
   }
}
