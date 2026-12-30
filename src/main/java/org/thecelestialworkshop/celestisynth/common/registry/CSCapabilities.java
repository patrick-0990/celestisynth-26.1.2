package org.thecelestialworkshop.celestisynth.common.registry;

import net.neoforged.bus.api.IEventBus;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;

public class CSCapabilities {
   public static void registerCapabilities(IEventBus modBus) {
      CSEntityCapabilityProvider.ATTACHMENTS.register(modBus);
   }
}
