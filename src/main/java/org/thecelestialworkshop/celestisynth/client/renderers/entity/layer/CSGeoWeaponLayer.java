package org.thecelestialworkshop.celestisynth.client.renderers.entity.layer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

public class CSGeoWeaponLayer<T extends Item & CSGeoItem> extends GeoRenderLayer<T> {
   private static final Function<ResourceLocation, RenderType> EMISSIVE = Util.memoize(
      tex -> RenderType.create(
         "celestisynth_weapon_emissive",
         DefaultVertexFormat.NEW_ENTITY,
         Mode.QUADS,
         1536,
         true,
         false,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
            .setTextureState(new TextureStateShard(tex, false, false))
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setOverlayState(RenderStateShard.OVERLAY)
            .createCompositeState(true)
      )
   );
   public final GeoItemRenderer<T> geoRenderer;

   public CSGeoWeaponLayer(GeoItemRenderer<T> entityRendererIn) {
      super(entityRendererIn);
      this.geoRenderer = entityRendererIn;
   }

   protected RenderType getRenderTypeEyes(T animatable) {
      return (RenderType)EMISSIVE.apply(this.getTextureResource(animatable));
   }

   protected RenderType getRenderTypeGlint() {
      return RenderType.entityGlint();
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
      RenderType eyes = this.getRenderTypeEyes(animatable);
      this.getRenderer()
         .reRender(
            bakedModel,
            poseStack,
            bufferSource,
            animatable,
            eyes,
            bufferSource.getBuffer(eyes),
            partialTick,
            packedLight,
            packedOverlay,
            Color.ofRGBA(1.0F, 1.0F, 1.0F, 0.5F).argbInt()
         );
      if (this.geoRenderer.getCurrentItemStack().isEnchanted()) {
         this.getRenderer()
            .reRender(
               bakedModel,
               poseStack,
               bufferSource,
               animatable,
               this.getRenderTypeGlint(),
               bufferSource.getBuffer(this.getRenderTypeGlint()),
               partialTick,
               packedLight,
               packedOverlay,
               Color.WHITE.argbInt()
            );
      }
   }
}
