package org.thecelestialworkshop.celestisynth.manager;

import net.neoforged.bus.api.IEventBus;
import org.thecelestialworkshop.celestisynth.api.item.CSArmorMaterials;
import org.thecelestialworkshop.celestisynth.common.compat.CompatRegistryManager;
import org.thecelestialworkshop.celestisynth.common.registry.CSAttributes;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlockEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSCapabilities;
import org.thecelestialworkshop.celestisynth.common.registry.CSCreativeTabs;
import org.thecelestialworkshop.celestisynth.common.registry.CSEnchantments;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSFeatures;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSLootModifiers;
import org.thecelestialworkshop.celestisynth.common.registry.CSMenuTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSRecipeTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSStructureModifiers;
import org.thecelestialworkshop.celestisynth.common.registry.CSStructures;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public final class CSRegistryManager {
   protected static void registerRegistries(IEventBus modBus) {
      CSAttributes.ATTRIBUTES.register(modBus);
      CSEntityTypes.ENTITY_TYPES.register(modBus);
      CSArmorMaterials.ARMOR_MATERIALS.register(modBus);
      CSItems.ITEMS.register(modBus);
      CSBlocks.BLOCKS.register(modBus);
      CSParticleTypes.PARTICLE_TYPES.register(modBus);
      CSBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modBus);
      CSSoundEvents.SOUND_EVENTS.register(modBus);
      CSFeatures.FEATURES.register(modBus);
      CSRecipeTypes.RECIPE_TYPES.register(modBus);
      CSRecipeTypes.RECIPE_SERIALIZERS.register(modBus);
      CSMenuTypes.MENU_TYPES.register(modBus);
      CSVisualTypes.VISUALS.register(modBus);
      CSStructures.STRUCTURE_TYPE.register(modBus);
      CSStructures.STRUCTURE_PIECE.register(modBus);
      CSCreativeTabs.CREATIVE_MODE_TABS.register(modBus);
      CSLootModifiers.LOOT_MODIFIERS.register(modBus);
      CSEnchantments.ENTITY_EFFECTS.register(modBus);
      CSMobEffects.MOB_EFFECTS.register(modBus);
      CSPlayerAnimations.ANIMATIONS.register(modBus);
      CSStructureModifiers.STRUCTURE_MODIFIER_SERIALIZERS.register(modBus);
      CSCapabilities.registerCapabilities(modBus);
      CompatRegistryManager.registerIntegratedRegistries(modBus);
   }
}
