package org.thecelestialworkshop.celestisynth.api.item;

import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.client.renderers.item.CSGeoWeaponRenderer;
import org.thecelestialworkshop.celestisynth.common.compat.bettercombat.SwingParticleContainer;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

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

   default AnimatableInstanceCache getAnimatableInstanceCache() {
      return GeckoLibUtil.createInstanceCache(this.cacheItem());
   }

   default <T extends Item & CSGeoItem> void initGeo(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private CSGeoWeaponRenderer<T> renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new CSGeoWeaponRenderer<>();
            }

            return this.renderer;
         }

         public @Nullable ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            return CSGeoItem.this.getArmPose();
         }
      });
   }

   default void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.weapon.none"))));
   }
}
