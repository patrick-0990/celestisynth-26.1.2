package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;

/**
 * Hides the F3+B hitboxes of effect entities. Hitboxes moved from EntityRenderDispatcher#renderHitbox (1.21.1) to
 * this debug renderer.
 */
@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
   @Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
   private void celestisynth$showHitboxes(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci) {
      if (entity.getType() == CSEntityTypes.CS_EFFECT.get()
         || entity.getType() == CSEntityTypes.RAINFALL_LASER_MARKER.get()
         || entity instanceof EffectControllerEntity) {
         ci.cancel();
      }
   }
}
