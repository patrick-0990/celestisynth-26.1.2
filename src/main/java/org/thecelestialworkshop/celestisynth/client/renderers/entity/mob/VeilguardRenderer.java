package org.thecelestialworkshop.celestisynth.client.renderers.entity.mob;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.models.entity.mob.VeilguardModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.GeoLayerSubmit;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Veilguard;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.Color;

public class VeilguardRenderer extends GeoEntityRenderer<Veilguard, LivingEntityRenderState> {
   private static final DataTicket<Integer> ACTION = DataTicket.create("celestisynth:veilguard_action", Integer.class);
   private static final DataTicket<Integer> HURT_TIME = DataTicket.create("celestisynth:veilguard_hurt_time", Integer.class);

   public VeilguardRenderer(Context renderManager) {
      super(renderManager, new VeilguardModel());
      this.withRenderLayer(new VeilguardRenderer.VeilguardGlowLayer(this));
   }

   @Override
   public void addRenderData(Veilguard animatable, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
      renderState.addGeckolibData(ACTION, animatable.getAction());
      renderState.addGeckolibData(HURT_TIME, animatable.hurtTime);
   }

   // Was VeilguardModel#setCustomAnimations: the body sways while hurt.
   @Override
   public void adjustModelBonesForRender(RenderPassInfo<LivingEntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
      int hurtTime = renderPassInfo.renderState().getOrDefaultGeckolibData(HURT_TIME, 0);
      if (hurtTime > 0) {
         snapshots.get("body").ifPresent(part -> part.setRotZ(-Mth.cos(hurtTime * 0.1F) * 0.15F));
      }
   }

   /**
    * Charging palms emit beam particles. 1.21.1 read the bone world positions in renderFinal; GeckoLib 5 only knows
    * them while the model is drawn, so a listener spawns the particle then.
    */
   @Override
   public void preRenderPass(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      super.preRenderPass(renderPassInfo, renderTasks);
      int action = renderPassInfo.renderState().getOrDefaultGeckolibData(ACTION, 0);
      if (action == 1 || action == 3) {
         renderPassInfo.addBonePositionListener("palmleft", (worldPos, modelPos, localPos) -> spawnBeamParticle(worldPos));
      }

      if (action == 2 || action == 3) {
         renderPassInfo.addBonePositionListener("palmright", (worldPos, modelPos, localPos) -> spawnBeamParticle(worldPos));
      }
   }

   private static void spawnBeamParticle(@Nullable Vec3 pos) {
      ClientLevel level = Minecraft.getInstance().level;
      if (pos != null && level != null) {
         RandomSource rand = level.getRandom();
         level.addParticle(
            CSParticleTypes.RAINFALL_BEAM.get(),
            pos.x(),
            pos.y(),
            pos.z(),
            rand.nextGaussian() * 0.05,
            rand.nextGaussian() * 0.05,
            rand.nextGaussian() * 0.05
         );
      }
   }

   public static class VeilguardGlowLayer extends GeoRenderLayer<Veilguard, Void, LivingEntityRenderState> {
      public static final Identifier GLOW = Celestisynth.prefix("textures/entity/mob/veilguard_glow.png");

      public VeilguardGlowLayer(GeoRenderer<Veilguard, Void, LivingEntityRenderState> renderer) {
         super(renderer);
      }

      @Override
      public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
         // ageInTicks is the entity's tick count plus the partial tick, so the pulse is now smooth.
         float r = 0.5F + Mth.sin(renderPassInfo.renderState().ageInTicks * 0.4F) * 0.5F;
         GeoLayerSubmit.resubmit(
            this.renderer, renderPassInfo, renderTasks, 1, RenderTypes.eyes(GLOW), Color.ofRGBA(r, r, r, 1.0F).argbInt(), 15728880, OverlayTexture.NO_OVERLAY
         );
      }
   }
}
