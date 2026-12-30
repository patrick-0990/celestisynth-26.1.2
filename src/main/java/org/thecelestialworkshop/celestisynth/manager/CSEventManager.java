package org.thecelestialworkshop.celestisynth.manager;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import org.thecelestialworkshop.celestisynth.api.animation.player.CSAnimator;
import org.thecelestialworkshop.celestisynth.client.events.CSClientMiscEvents;
import org.thecelestialworkshop.celestisynth.client.events.CSClientSetupEvents;
import org.thecelestialworkshop.celestisynth.common.events.CSCommonMiscEvents;
import org.thecelestialworkshop.celestisynth.common.events.CSCommonSetupEvents.CSForgeSetupEvents;
import org.thecelestialworkshop.celestisynth.common.events.CSCommonSetupEvents.CSModSetupEvents;

public final class CSEventManager {
   protected static void registerEvents(IEventBus modBus, IEventBus forgeBus) {
      registerClientEvents(modBus, forgeBus);
      registerCommonEvents(modBus, forgeBus);
      registerServerEvents(modBus, forgeBus);
   }

   private static void registerClientEvents(IEventBus modBus, IEventBus forgeBus) {
      if (FMLEnvironment.getDist().isClient()) {
         modBus.register(CSClientSetupEvents.class);
         forgeBus.register(CSClientMiscEvents.class);
         modBus.addListener(CSAnimator::registerAnimationLayer);
      }
   }

   private static void registerCommonEvents(IEventBus modBus, IEventBus forgeBus) {
      modBus.register(CSModSetupEvents.class);
      modBus.register(CSNetworkManager.class);
      forgeBus.register(CSForgeSetupEvents.class);
      forgeBus.register(CSCommonMiscEvents.class);
      forgeBus.register(CSCommandsManager.class);
   }

   private static void registerServerEvents(IEventBus modBus, IEventBus forgeBus) {
      if (FMLEnvironment.getDist().isDedicatedServer()) {
      }
   }
}
