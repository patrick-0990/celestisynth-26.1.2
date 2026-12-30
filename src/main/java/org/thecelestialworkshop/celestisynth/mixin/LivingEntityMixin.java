package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageTypes;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
   @Unique
   private DamageSource celestisynth$source;

   public LivingEntityMixin(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Inject(method = "playHurtSound", at = @At("HEAD"), cancellable = true)
   protected void playHurtSound(DamageSource pSource, CallbackInfo ci) {
      if (pSource.is(CSDamageTypes.RAPID_PLAYER_ATTACK) && this.tickCount % 5 != 0) {
         ci.cancel();
      }
   }

   @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V", shift = Shift.BEFORE))
   private void capture(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      this.celestisynth$source = source;
   }

   @ModifyArg(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"), index = 0)
   private double modifyApplyKnockbackArgs(double pStrength) {
      return !this.celestisynth$source.is(CSDamageTypes.BASIC_PLAYER_ATTACK_NOKB) && !this.celestisynth$source.is(CSDamageTypes.RAPID_PLAYER_ATTACK_NOKB)
         ? pStrength
         : 0.0;
   }
}
