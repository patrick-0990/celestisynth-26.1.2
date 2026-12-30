package org.thecelestialworkshop.celestisynth.common.compat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * Entry point for optional mod integrations.
 *
 * <p>The integration sub-packages (Better Combat, Iron's Spells 'n Spellbooks, JEI, Apotheosis) are
 * excluded from compilation in the 26.1.2 port until each mod publishes a 26.1 build. Their sources are
 * kept untouched so they can be re-enabled later; see {@code build.gradle}.
 */
public class CompatRegistryManager {
   public static void registerIntegratedRegistries(IEventBus modBus) {
      // TODO(integration): Iron's Spells 'n Spellbooks has no 26.1 build yet (ISSCompatItems).
   }

   public static void manageCompatAttributes(ItemAttributeModifierEvent event) {
      // TODO(integration): Iron's Spells 'n Spellbooks has no 26.1 build yet (ISSItemUtil).
   }
}
