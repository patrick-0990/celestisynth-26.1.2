package org.thecelestialworkshop.celestisynth.common.item.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.AnimationState;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.util.Color;
import com.geckolib.util.RenderUtil;

public class StarlitFactoryBlockItem extends BlockItem implements GeoAnimatable {
   private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

   public StarlitFactoryBlockItem(Block block, Properties properties) {
      super(block, properties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private StarlitFactoryBlockItem.StarlitFactoryBlockItemRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new StarlitFactoryBlockItem.StarlitFactoryBlockItemRenderer();
            }

            return this.renderer;
         }
      });
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController(this, "controller", 0, this::predicate));
   }

   private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> tAnimationState) {
      return PlayState.STOP;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public double getTick(Object itemStack) {
      return RenderUtil.getCurrentTick();
   }

   public static class StarlitFactoryBlockItemModel extends GeoModel<StarlitFactoryBlockItem> {
      public Identifier getAnimationResource(StarlitFactoryBlockItem animatable) {
         return Celestisynth.prefix("animations/starlit_factory.animation.json");
      }

      public Identifier getModelResource(StarlitFactoryBlockItem animatable) {
         return Celestisynth.prefix("geo/starlit_factory.geo.json");
      }

      public Identifier getTextureResource(StarlitFactoryBlockItem entity) {
         return Celestisynth.prefix("textures/block/starlit_factory.png");
      }
   }

   public static class StarlitFactoryBlockItemRenderer extends GeoItemRenderer<StarlitFactoryBlockItem> {
      private static final Identifier GLOW_LAYER = Celestisynth.prefix("textures/block/starlit_factory_glow.png");

      public StarlitFactoryBlockItemRenderer() {
         super(new StarlitFactoryBlockItem.StarlitFactoryBlockItemModel());
      }

      public void renderRecursively(
         PoseStack poseStack,
         StarlitFactoryBlockItem animatable,
         GeoBone bone,
         RenderType renderType,
         MultiBufferSource bufferSource,
         VertexConsumer buffer,
         boolean isReRender,
         float partialTick,
         int packedLight,
         int packedOverlay,
         int colour
      ) {
         super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
         assert Minecraft.getInstance().player != null;
         float modifiedAlpha = 0.6F + Mth.sin(Minecraft.getInstance().player.tickCount * 0.4F) * 0.4F;
         super.renderRecursively(
            poseStack,
            animatable,
            bone,
            renderType,
            bufferSource,
            bufferSource.getBuffer(RenderType.eyes(GLOW_LAYER)),
            isReRender,
            partialTick,
            packedLight,
            packedOverlay,
            Color.ofRGBA(modifiedAlpha, modifiedAlpha, modifiedAlpha, 1.0F).argbInt()
         );
      }
   }
}
