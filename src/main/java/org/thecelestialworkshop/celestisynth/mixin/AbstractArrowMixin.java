package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin extends Projectile {
   private AbstractArrowMixin(EntityType<? extends Projectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Redirect(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;length()D"))
   private double onHitModifyDelta(Vec3 instance) {
      return this.getClass().isAssignableFrom(RainfallArrow.class) ? 1.0 : instance.length();
   }

   @Redirect(
      method = "onHitEntity",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
   )
   protected void onHitEntity(AbstractArrow instance, Vec3 vec3) {
      // Only Rainfall arrows keep their speed. 1.21.1 dropped this call for every arrow, so vanilla arrows bounced back
      // off an entity without slowing down; they are slowed again here.
      if (!this.getClass().isAssignableFrom(RainfallArrow.class)) {
         instance.setDeltaMovement(vec3);
      }
   }
}
