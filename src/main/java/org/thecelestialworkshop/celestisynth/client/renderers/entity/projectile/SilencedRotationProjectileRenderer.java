package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Base renderer for the mod's non-living GeckoLib entities (projectiles and effects).
 *
 * <p>GeckoLib 4 did not rotate non-living entities by their yaw, so these renderers rotate the model themselves.
 * GeckoLib 5 applies the entity yaw to every entity, which would rotate them twice: this base sets the body yaw
 * back to 0 and captures the interpolated yaw and pitch for subclasses to use at submit time.
 */
public class SilencedRotationProjectileRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T, EntityRenderState> {
   public static final DataTicket<Float> LERPED_YAW = DataTicket.create("celestisynth:lerped_yaw", Float.class);
   public static final DataTicket<Float> LERPED_PITCH = DataTicket.create("celestisynth:lerped_pitch", Float.class);

   public SilencedRotationProjectileRenderer(Context renderManager, GeoModel<T> modelProvider) {
      super(renderManager, modelProvider);
   }

   @Override
   public void captureDefaultRenderState(T animatable, @Nullable Void relatedObject, EntityRenderState renderState, float partialTick) {
      super.captureDefaultRenderState(animatable, relatedObject, renderState, partialTick);
      renderState.addGeckolibData(DataTickets.ENTITY_BODY_YAW, 0.0F);
      renderState.addGeckolibData(LERPED_YAW, Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()));
      renderState.addGeckolibData(LERPED_PITCH, Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot()));
   }

   protected static float yaw(EntityRenderState renderState) {
      return renderState.getOrDefaultGeckolibData(LERPED_YAW, 0.0F);
   }

   protected static float pitch(EntityRenderState renderState) {
      return renderState.getOrDefaultGeckolibData(LERPED_PITCH, 0.0F);
   }
}
