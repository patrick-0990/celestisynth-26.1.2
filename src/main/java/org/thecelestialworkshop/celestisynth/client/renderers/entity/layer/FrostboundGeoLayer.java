package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

public class FrostboundGeoLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
   public FrostboundGeoLayer(GeoRenderer<T> entityRendererIn) {
      super(entityRendererIn);
   }

   protected RenderType getRenderType(T animatable) {
      return RenderType.eyes(this.getTextureResource(animatable));
   }

   public void render(
      PoseStack poseStack,
      T animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      if (animatable instanceof LivingEntity living) {
         CSEntityCapabilityProvider.get(living)
            .ifPresent(
               data -> {
                  if (data.getFrostbound() > 0) {
                     this.getRenderer()
                        .reRender(
                           bakedModel,
                           poseStack,
                           bufferSource,
                           animatable,
                           this.getRenderType(animatable),
                           bufferSource.getBuffer(this.getRenderType(animatable)),
                           partialTick,
                           packedLight,
                           packedOverlay,
                           Color.ofRGBA(0.0F, 0.3F, 1.0F, 1.0F).argbInt()
                        );
                  }
               }
            );
      }
   }
}
