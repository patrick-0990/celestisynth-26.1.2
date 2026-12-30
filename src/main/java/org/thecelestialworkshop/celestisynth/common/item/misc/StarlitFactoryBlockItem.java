package org.thecelestialworkshop.celestisynth.common.item.misc;

import com.google.common.base.Suppliers;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.object.PlayState;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.PulsingGlowGeoLayer;

public class StarlitFactoryBlockItem extends BlockItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public StarlitFactoryBlockItem(Block block, Properties properties) {
      super(block, properties);
      GeoItem.registerSyncedAnimatable(this);
   }

   @Override
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(new GeoRenderProvider() {
         private final Supplier<StarlitFactoryBlockItem.StarlitFactoryBlockItemRenderer> renderer = Suppliers.memoize(
            StarlitFactoryBlockItem.StarlitFactoryBlockItemRenderer::new
         );

         @Override
         public @Nullable GeoItemRenderer<?> getGeoItemRenderer() {
            return this.renderer.get();
         }
      });
   }

   @Override
   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController<>("controller", 0, test -> PlayState.STOP));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public static class StarlitFactoryBlockItemModel extends GeoModel<StarlitFactoryBlockItem> {
      @Override
      public Identifier getAnimationResource(StarlitFactoryBlockItem animatable) {
         return Celestisynth.prefix("starlit_factory");
      }

      @Override
      public Identifier getModelResource(GeoRenderState renderState) {
         return Celestisynth.prefix("starlit_factory");
      }

      @Override
      public Identifier getTextureResource(GeoRenderState renderState) {
         return Celestisynth.prefix("textures/block/starlit_factory.png");
      }
   }

   public static class StarlitFactoryBlockItemRenderer extends GeoItemRenderer<StarlitFactoryBlockItem> {
      private static final Identifier GLOW_LAYER = Celestisynth.prefix("textures/block/starlit_factory_glow.png");

      public StarlitFactoryBlockItemRenderer() {
         super(new StarlitFactoryBlockItem.StarlitFactoryBlockItemModel());
         this.withRenderLayer(renderer -> new PulsingGlowGeoLayer<>(renderer, GLOW_LAYER, 0.4F));
      }
   }
}
