package org.thecelestialworkshop.celestisynth.client.renderers.entity.state;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;

/**
 * Entity data the render hooks need. Renderers only see a render state since 1.21.2, so the entity capability is
 * copied into it when the state is extracted.
 */
public final class CSRenderData {
   /** Hides the entity entirely (see CSClientMiscEvents#onLivingRender). */
   public static final ContextKey<Boolean> TRUE_INVISIBLE = new ContextKey<>(Celestisynth.prefix("true_invisible"));
   /** Frostbound entities get their texture drawn again as a glowing layer. */
   public static final ContextKey<Boolean> FROSTBOUND = new ContextKey<>(Celestisynth.prefix("frostbound"));
   /** Entities marked by a phantom tag burn with a dark green flame. */
   public static final ContextKey<Boolean> PHANTOM_FLAME = new ContextKey<>(Celestisynth.prefix("phantom_flame"));

   private CSRenderData() {
   }

   public static boolean has(EntityRenderState state, ContextKey<Boolean> key) {
      return Boolean.TRUE.equals(state.getRenderData(key));
   }

   @SuppressWarnings("unchecked")
   public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
      Class<? extends EntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState>> livingRenderer =
         (Class<? extends EntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState>>)(Class<?>)LivingEntityRenderer.class;
      event.<LivingEntity, LivingEntityRenderState>registerEntityModifier(livingRenderer, (entity, state) -> {
         CSEntityCapabilityProvider.get(entity).ifPresent(data -> {
            state.setRenderData(TRUE_INVISIBLE, data.getTrueInvisibility() > 0);
            state.setRenderData(FROSTBOUND, data.getFrostbound() > 0);
         });
      });
      // Every renderer, GeckoLib ones included, as the 1.21.1 EntityRenderer#render hook was.
      Class<? extends EntityRenderer<? extends Entity, ? extends EntityRenderState>> anyRenderer =
         (Class<? extends EntityRenderer<? extends Entity, ? extends EntityRenderState>>)(Class<?>)EntityRenderer.class;
      event.<Entity, EntityRenderState>registerEntityModifier(anyRenderer, (entity, state) -> {
         if (entity instanceof LivingEntity living) {
            CSEntityCapabilityProvider.get(living).ifPresent(data -> state.setRenderData(PHANTOM_FLAME, data.getPhantomTagSource() != null));
         }
      });
   }
}
