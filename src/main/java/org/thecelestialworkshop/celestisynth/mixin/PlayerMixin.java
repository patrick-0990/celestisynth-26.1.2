package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements PlayerMixinSupport {
   private static final String SCREENSHAKE_DURATION = "cs.screenShakeDuration";
   private static final String SCREENSHAKE_FADEOUTBEGIN = "cs.screenShakeFadeoutStart";
   private static final String SCREENSHAKE_INTENSITY = "cs.screenShakeIntensity";
   private static final String PULSE_SCALE = "cs.pulseScale";
   private static final String PULSE_TIME_SPEED = "cs.pulseTimeSpeed";
   private static final String CHANT_MESSAGE = "cs.chantMessage";
   private static final String CHANT_TIME = "cs.chantTime";
   private static final String CHANT_COLOR = "cs.chantColor";
   private static final String KERES_TIME = "cs.keresTime";
   private static final String KERES_IMAGE = "cs.keresImage";

   private PlayerMixin(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Shadow
   public abstract Inventory getInventory();

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   public void celestisynth$attack(Entity pTarget, CallbackInfo ci) {
      if (this.cancelCI(this.getMainHandItem()) || this.cancelCI(this.getOffhandItem())) {
         ci.cancel();
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   public void celestisynth$tick(CallbackInfo ci) {
      if (this.level().isClientSide()) {
         if (this.getScreenShakeDuration() > 0) {
            if (this.getScreenShakeIntensity() > 1.0F) {
               this.setScreenShakeIntensity(1.0F);
            }

            this.setScreenShakeDuration(this.getScreenShakeDuration() - 1);
            if (this.getScreenShakeDuration() < this.getScreenShakeFadeoutBegin()) {
               this.setScreenShakeIntensity(Math.max(0.0F, this.getScreenShakeIntensity() - 0.001F));
            }
         }

         if (this.getPulseScale() > 0) {
            this.setPulseScale(Math.max(0, this.getPulseScale() - this.getPulseTimeSpeed()));
         }

         if (this.getChantMark() < 20) {
            this.setChantMark(Math.min(this.getChantMark() + 1, 20));
         }

         if (this.getTexturePulseMark() < 20) {
            this.setTexturePulseMark(Math.min(this.getTexturePulseMark() + 1, 20));
         }
      }
   }

   @Override
   public String getChantMessage() {
      return this.getPersistentData().getStringOr("cs.chantMessage", "");
   }

   @Override
   public void setChantMessage(String message) {
      this.getPersistentData().putString("cs.chantMessage", message);
   }

   @Override
   public int getChantMark() {
      return this.getPersistentData().getIntOr("cs.chantTime", 0);
   }

   @Override
   public void setChantMark(int time) {
      this.getPersistentData().putInt("cs.chantTime", time);
   }

   @Override
   public int getChantColor() {
      return this.getPersistentData().getIntOr("cs.chantColor", 0);
   }

   @Override
   public void setChantColor(int color) {
      this.getPersistentData().putInt("cs.chantColor", color);
   }

   @Override
   public int getTexturePulseMark() {
      return this.getPersistentData().getIntOr("cs.keresTime", 0);
   }

   @Override
   public void setTexturePulseMark(int time) {
      this.getPersistentData().putInt("cs.keresTime", time);
   }

   @Override
   public String getTexturePulseImage() {
      return this.getPersistentData().getStringOr("cs.keresImage", "");
   }

   @Override
   public void setTexturePulseImage(String order) {
      this.getPersistentData().putString("cs.keresImage", order);
   }

   @Override
   public int getPulseScale() {
      return this.getPersistentData().getIntOr("cs.pulseScale", 0);
   }

   @Override
   public void setPulseScale(int scale) {
      this.getPersistentData().putInt("cs.pulseScale", scale);
   }

   @Override
   public int getPulseTimeSpeed() {
      return this.getPersistentData().getIntOr("cs.pulseTimeSpeed", 0);
   }

   @Override
   public void setPulseTimeSpeed(int speed) {
      this.getPersistentData().putInt("cs.pulseTimeSpeed", speed);
   }

   @Override
   public int getScreenShakeDuration() {
      return this.getPersistentData().getIntOr("cs.screenShakeDuration", 0);
   }

   @Override
   public void setScreenShakeDuration(int duration) {
      this.getPersistentData().putInt("cs.screenShakeDuration", duration);
   }

   @Override
   public int getScreenShakeFadeoutBegin() {
      return this.getPersistentData().getIntOr("cs.screenShakeFadeoutStart", 0);
   }

   @Override
   public void setScreenShakeFadeoutBegin(int beginByValue) {
      this.getPersistentData().putInt("cs.screenShakeFadeoutStart", beginByValue);
   }

   @Override
   public float getScreenShakeIntensity() {
      return this.getPersistentData().getFloatOr("cs.screenShakeIntensity", 0.0F);
   }

   @Override
   public void setScreenShakeIntensity(float intensity) {
      this.getPersistentData().putFloat("cs.screenShakeIntensity", intensity);
   }

   private boolean cancelCI(ItemStack stack) {
      if (stack.getItem() instanceof CSWeapon) {
         CompoundTag controllerTag = StackTagUtil.elementOrNull(stack, "csController");
         if (controllerTag != null) {
            return controllerTag.getBooleanOr("cs.hasAnimationBegun", false);
         }
      }

      return false;
   }
}
