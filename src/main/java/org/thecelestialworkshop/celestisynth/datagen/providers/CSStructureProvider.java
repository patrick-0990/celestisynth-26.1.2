package org.thecelestialworkshop.celestisynth.datagen.providers;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class CSStructureProvider {
   public static class StructureSets {
      public static void bootstrap(BootstrapContext<StructureSet> ctx) {
         HolderGetter<Structure> structureRegistry = ctx.lookup(Registries.STRUCTURE);
      }
   }

   public static class Structures {
      public static void bootstrap(BootstrapContext<Structure> ctx) {
         HolderGetter<Biome> biomeRegistry = ctx.lookup(Registries.BIOME);
      }
   }
}
