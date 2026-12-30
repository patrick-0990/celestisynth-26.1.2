package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public class CSMobSpawns {
   public static final ResourceKey<StructureModifier> NETHER_FORTRESS_SPAWNS = ResourceKey.create(
      Keys.STRUCTURE_MODIFIERS, Celestisynth.prefix("nether_fortress_spawns")
   );
}
