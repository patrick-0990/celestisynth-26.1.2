package org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SilencedRotationProjectileRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
   public SilencedRotationProjectileRenderer(Context renderManager, GeoModel<T> modelProvider) {
      super(renderManager, modelProvider);
   }
}
