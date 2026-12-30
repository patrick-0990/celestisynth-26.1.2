package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlockTagPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.Tags.Biomes;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import org.thecelestialworkshop.celestisynth.common.registry.CSFeatures;

public class CSFeatureProvider {
   public static class BiomeModifiers {
      public static void bootstrap(BootstrapContext<BiomeModifier> ctx) {
         HolderGetter<PlacedFeature> featureRegistry = ctx.lookup(Registries.PLACED_FEATURE);
         HolderGetter<Biome> biomeRegistry = ctx.lookup(Registries.BIOME);
         ctx.register(
            CSFeatures.SOLAR_CRATER_MODIFIER,
            new AddFeaturesBiomeModifier(
               biomeRegistry.getOrThrow(BiomeTags.IS_NETHER),
               HolderSet.direct(new Holder[]{featureRegistry.getOrThrow(CSFeatures.SOLAR_CRATER_PLACED)}),
               Decoration.SURFACE_STRUCTURES
            )
         );
         ctx.register(
            CSFeatures.LUNAR_CRATER_MODIFIER,
            new AddFeaturesBiomeModifier(
               biomeRegistry.getOrThrow(BiomeTags.IS_OVERWORLD),
               HolderSet.direct(new Holder[]{featureRegistry.getOrThrow(CSFeatures.LUNAR_CRATER_PLACED)}),
               Decoration.UNDERGROUND_STRUCTURES
            )
         );
         ctx.register(
            CSFeatures.ZEPHYR_DEPOSIT_MODIFIER,
            new AddFeaturesBiomeModifier(
               biomeRegistry.getOrThrow(Biomes.IS_MOUNTAIN),
               HolderSet.direct(new Holder[]{featureRegistry.getOrThrow(CSFeatures.ZEPHYR_DEPOSIT_PLACED)}),
               Decoration.SURFACE_STRUCTURES
            )
         );
         ctx.register(
            CSFeatures.WINTEREIS_SPIKES_MODIFIER,
            new AddFeaturesBiomeModifier(
               biomeRegistry.getOrThrow(Biomes.IS_COLD_OVERWORLD),
               HolderSet.direct(new Holder[]{featureRegistry.getOrThrow(CSFeatures.WINTEREIS_SPIKES_PLACED)}),
               Decoration.UNDERGROUND_STRUCTURES
            )
         );
      }
   }

   public static class ConfiguredFeatures {
      public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> ctx) {
         ctx.register(CSFeatures.SOLAR_CRATER_CONFIGURED, new ConfiguredFeature((Feature)CSFeatures.SOLAR_CRATER.get(), new NoneFeatureConfiguration()));
         ctx.register(CSFeatures.LUNAR_CRATER_CONFIGURED, new ConfiguredFeature((Feature)CSFeatures.LUNAR_CRATER.get(), new NoneFeatureConfiguration()));
         ctx.register(CSFeatures.ZEPHYR_DEPOSIT_CONFIGURED, new ConfiguredFeature((Feature)CSFeatures.ZEPHYR_DEPOSIT.get(), new NoneFeatureConfiguration()));
         ctx.register(CSFeatures.WINTEREIS_SPIKES_CONFIGURED, new ConfiguredFeature((Feature)CSFeatures.WINTEREIS_SPIKES.get(), new NoneFeatureConfiguration()));
      }
   }

   public static class PlacedFeatures {
      public static void bootstrap(BootstrapContext<PlacedFeature> ctx) {
         ctx.register(
            CSFeatures.SOLAR_CRATER_PLACED,
            new PlacedFeature(
               ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CSFeatures.SOLAR_CRATER_CONFIGURED),
               List.of(RarityFilter.onAverageOnceEvery(85), CountOnEveryLayerPlacement.of(1), BiomeFilter.biome())
            )
         );
         ctx.register(
            CSFeatures.LUNAR_CRATER_PLACED,
            new PlacedFeature(
               ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CSFeatures.LUNAR_CRATER_CONFIGURED),
               List.of(
                  RarityFilter.onAverageOnceEvery(17),
                  HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.aboveBottom(0), VerticalAnchor.absolute(30))),
                  EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), MatchingBlockTagPredicate.ONLY_IN_AIR_PREDICATE, 12),
                  BiomeFilter.biome()
               )
            )
         );
         ctx.register(
            CSFeatures.ZEPHYR_DEPOSIT_PLACED,
            new PlacedFeature(
               ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CSFeatures.ZEPHYR_DEPOSIT_CONFIGURED),
               List.of(
                  RarityFilter.onAverageOnceEvery(7),
                  HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(100), VerticalAnchor.absolute(320))),
                  BiomeFilter.biome()
               )
            )
         );
         ctx.register(
            CSFeatures.WINTEREIS_SPIKES_PLACED,
            new PlacedFeature(
               ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CSFeatures.WINTEREIS_SPIKES_CONFIGURED),
               List.of(
                  CountPlacement.of(2),
                  HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(60))),
                  EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), MatchingBlockTagPredicate.ONLY_IN_AIR_PREDICATE, 12),
                  BiomeFilter.biome()
               )
            )
         );
      }
   }
}
