package org.thecelestialworkshop.celestisynth.mixin;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.commands.CommandSource;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;

@Mixin(Entity.class)
public abstract class EntityMixin implements Nameable, EntityAccess, CommandSource {
   @Inject(method = "isInvisible", at = @At("HEAD"), cancellable = true)
   public void isInvisible(CallbackInfoReturnable<Boolean> cir) {
      if (this.celestisynth$thisEntity() instanceof LivingEntity living) {
         AtomicBoolean flag = new AtomicBoolean(false);
         CSEntityCapabilityProvider.get(living).ifPresent(data -> flag.set(data.getTrueInvisibility() > 0));
         if (flag.get()) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(method = "isInvisibleTo", at = @At("HEAD"), cancellable = true)
   public void isInvisibleTo(Player pPlayer, CallbackInfoReturnable<Boolean> cir) {
      if (this.celestisynth$thisEntity() instanceof LivingEntity living) {
         AtomicBoolean flag = new AtomicBoolean(false);
         CSEntityCapabilityProvider.get(living).ifPresent(data -> flag.set(data.getTrueInvisibility() > 0));
         if (flag.get()) {
            cir.setReturnValue(true);
         }
      }
   }

   @Unique
   public Entity celestisynth$thisEntity() {
      return (Entity)(Object)this;
   }
}
