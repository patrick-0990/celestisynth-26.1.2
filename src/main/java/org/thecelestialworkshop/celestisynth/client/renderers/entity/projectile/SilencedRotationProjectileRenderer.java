package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.Entity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class SilencedRotationProjectileRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
   public SilencedRotationProjectileRenderer(Context renderManager, GeoModel<T> modelProvider) {
      super(renderManager, modelProvider);
   }
}
