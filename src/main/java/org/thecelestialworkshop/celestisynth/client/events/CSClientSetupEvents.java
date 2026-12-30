package org.thecelestialworkshop.celestisynth.client.events;

import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.render.SpellBookCurioRenderer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryScreen;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.FrostboundShardModel;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.RainfallLaserModel;
import org.thecelestialworkshop.celestisynth.client.models.entity.projectile.SolarisBombModel;
import org.thecelestialworkshop.celestisynth.client.particles.BreezebrokenParticle.Provider;
import org.thecelestialworkshop.celestisynth.client.particles.CrescentiaFireworkParticle.Blue;
import org.thecelestialworkshop.celestisynth.client.particles.CrescentiaFireworkParticle.Pink;
import org.thecelestialworkshop.celestisynth.client.particles.CrescentiaFireworkParticle.Purple;
import org.thecelestialworkshop.celestisynth.client.renderers.blockentity.CelestialCraftingTableBlockEntityRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.blockentity.StarlitFactoryRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.boss.TempestBossRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.mob.StarMonolithRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.mob.TraverserRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.mob.VeilguardRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.CrescentiaDragonRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.FrostboundShardRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.KeresRendRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.KeresShadowRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.KeresSlashRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.RainfallLaserRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.RainfallTurretRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.projectile.SolarisBombRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.CSEffectEntityRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.NullRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.AbilityComponent.Data;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.AbilityComponent.Renderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.CSTooltipRenderer.BorderData;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.CSTooltipRenderer.BorderRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.CSTooltipRenderer.MenuData;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.CSTooltipRenderer.MenuRenderer;
import org.thecelestialworkshop.celestisynth.common.compat.spellbooks.ISSCompatItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlockEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSGuiOverlays;
import org.thecelestialworkshop.celestisynth.common.registry.CSMenuTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

public class CSClientSetupEvents {
   @SubscribeEvent
   public static void onRegisterRenderersEvent(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)CSEntityTypes.TRAVERSER.get(), TraverserRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.VEILGUARD.get(), VeilguardRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.TEMPEST.get(), TempestBossRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.CS_EFFECT.get(), CSEffectEntityRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.CRESCENTIA_RANGED.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.BREEZEBREAKER_TORNADO.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.POLTERGEIST_WARD.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.RAINFALL_RAIN.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.FROSTBOUND_ICE_CAST.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.KERES_SMASH.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.RAINFALL_ARROW.get(), RainfallLaserRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.FROSTBOUND_SHARD.get(), FrostboundShardRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.SOLARIS_BOMB.get(), SolarisBombRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.CRESCENTIA_DRAGON.get(), CrescentiaDragonRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.KERES_SHADOW.get(), KeresShadowRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.KERES_REND.get(), KeresRendRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.RAINFALL_TURRET.get(), RainfallTurretRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.STAR_MONOLITH.get(), StarMonolithRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.KERES_SLASH.get(), KeresSlashRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.KERES_SLASH_WAVE.get(), NullRenderer::new);
      event.registerEntityRenderer((EntityType)CSEntityTypes.AQUAFLORA_CAMERA.get(), NullRenderer::new);
      event.registerBlockEntityRenderer(
         (BlockEntityType)CSBlockEntityTypes.CELESTIAL_CRAFTING_TABLE_TILE.get(), context -> new CelestialCraftingTableBlockEntityRenderer()
      );
      event.registerBlockEntityRenderer((BlockEntityType)CSBlockEntityTypes.STARLIT_FACTORY_TILE.get(), context -> new StarlitFactoryRenderer());
   }

   @SubscribeEvent
   public static void onRegisterLayerDefinitionsEvent(RegisterLayerDefinitions event) {
      event.registerLayerDefinition(FrostboundShardModel.LAYER_LOCATION, FrostboundShardModel::createBodyLayer);
      event.registerLayerDefinition(RainfallLaserModel.LAYER_LOCATION, RainfallLaserModel::createBodyLayer);
      event.registerLayerDefinition(SolarisBombModel.LAYER_LOCATION, SolarisBombModel::createBodyLayer);
   }

   @SubscribeEvent
   public static void onRegisterTooltipComponent(RegisterClientTooltipComponentFactoriesEvent event) {
      event.register(BorderData.class, component -> new BorderRenderer());
      event.register(MenuData.class, component -> new MenuRenderer(component.tab()));
      event.register(Data.class, Renderer::new);
      event.register(
         org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.PassiveComponent.Data.class,
         org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.PassiveComponent.Renderer::new
      );
   }

   @SubscribeEvent
   public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)CSMenuTypes.STARLIT_FACTORY.get(), StarlitFactoryScreen::new);
   }

   @SubscribeEvent
   public static void onFMLClientSetupEvent(FMLClientSetupEvent event) {
      if (CSIntegrationManager.checkIronsSpellbooks()) {
         ISSCompatItems.SPELLBOOKS_ITEMS
            .getEntries()
            .stream()
            .filter(item -> item.get() instanceof SpellBook)
            .forEach(item -> CuriosRendererRegistry.register((Item)item.get(), SpellBookCurioRenderer::new));
      }
   }

   @SubscribeEvent
   public static void onRegisterGuiOverlaysEvent(RegisterGuiLayersEvent event) {
      event.registerAboveAll(Celestisynth.prefix("keres_carnage_incarnate"), CSGuiOverlays.KERES_CARNAGE_INCARNATE_OVERLAY);
   }

   @SubscribeEvent
   public static void onRegisterParticleProvidersEvent(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)CSParticleTypes.BREEZEBROKEN.get(), Provider::new);
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.RAINFALL_BEAM.get(), org.thecelestialworkshop.celestisynth.client.particles.RainfallBeamParticle.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.RAINFALL_BEAM_QUASAR.get(),
         org.thecelestialworkshop.celestisynth.client.particles.RainfallBeamParticle.Quasar.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.RAINFALL_ENERGY.get(), org.thecelestialworkshop.celestisynth.client.particles.RainfallEnergyParticle.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
         org.thecelestialworkshop.celestisynth.client.particles.RainfallEnergyParticle.Small.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.WATER_DROP.get(), org.thecelestialworkshop.celestisynth.client.particles.WaterDropParticle.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.KERES_OMEN.get(), org.thecelestialworkshop.celestisynth.client.particles.KeresOmenParticle.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.KERES_ASH.get(), org.thecelestialworkshop.celestisynth.client.particles.SlowFallParticle.Ash.Provider::new
      );
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.SOLARIS_FLAME.get(), org.thecelestialworkshop.celestisynth.client.particles.SlowFallParticle.Provider::new
      );
      event.registerSpriteSet((ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_PURPLE.get(), Purple::new);
      event.registerSpriteSet((ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_PINK.get(), Pink::new);
      event.registerSpriteSet((ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_BLUE.get(), Blue::new);
      event.registerSpriteSet(
         (ParticleType)CSParticleTypes.PULSATION.get(), org.thecelestialworkshop.celestisynth.client.particles.PulsationParticle.Provider::new
      );
   }
}
