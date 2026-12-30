package org.thecelestialworkshop.celestisynth.api.item;

import com.google.common.base.Suppliers;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.util.GeckoLibUtil;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.renderers.item.CSGeoWeaponRenderer;

/**
 * A Celestisynth weapon rendered with GeckoLib.
 *
 * <p>GeckoLib 5 keeps the item renderer inside the {@link AnimatableInstanceCache}, so each item keeps a single
 * cache in {@link Caches} instead of creating one per call as in 1.21.1. The arm pose is registered through
 * {@code RegisterClientExtensionsEvent} in {@code CSClientSetupEvents}.
 */
public interface CSGeoItem extends GeoItem {
   String geoIdentifier();

   default String model(ItemStack stack) {
      return this.geoIdentifier();
   }

   default String texture(ItemStack stack) {
      return this.geoIdentifier();
   }

   GeoAnimatable cacheItem();

   default ArmPose getArmPose() {
      return ArmPose.ITEM;
   }

   @Nullable
   default SwingParticleContainer getSwingContainer(LivingEntity holder, ItemStack stack) {
      return null;
   }

   @Override
   default AnimatableInstanceCache getAnimatableInstanceCache() {
      return Caches.CACHES.computeIfAbsent(this.cacheItem(), GeckoLibUtil::createInstanceCache);
   }

   @Override
   default void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(new GeoRenderProvider() {
         private final Supplier<CSGeoWeaponRenderer<?>> renderer = Suppliers.memoize(CSGeoWeaponRenderer::new);

         @Override
         public @Nullable GeoItemRenderer<?> getGeoItemRenderer() {
            return this.renderer.get();
         }
      });
   }

   @Override
   default void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>("weapon", test -> test.setAndContinue(RawAnimation.begin().thenLoop("animation.weapon.none"))));
   }

   final class Caches {
      private static final Map<GeoAnimatable, AnimatableInstanceCache> CACHES = new ConcurrentHashMap<>();

      private Caches() {
      }
   }
}
