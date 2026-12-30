package org.thecelestialworkshop.celestisynth.common.events;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.Cloner.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing.Builder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Veilguard;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;
import org.thecelestialworkshop.celestisynth.common.registry.CSAttributes;
import org.thecelestialworkshop.celestisynth.common.registry.CSEnchantments;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSAdvancementProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSBlockstateProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSDamageTypeProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSGlobalLootModifiersProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSItemModelProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSLootTableProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSRecipeProvider;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSFeatureProvider.BiomeModifiers;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSFeatureProvider.ConfiguredFeatures;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSFeatureProvider.PlacedFeatures;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSMobSpawnProvider.StructureModifiers;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSStructureProvider.StructureSets;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSStructureProvider.Structures;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.BiomeHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.BlockHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.DamageTypeHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.EntityTypeHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.ItemHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSTagsProvider.StructureHandler;
import org.thecelestialworkshop.celestisynth.datagen.providers.compat.CSBetterCombatProvider;

public class CSCommonSetupEvents {
   public static class CSForgeSetupEvents {
      @SubscribeEvent
      public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
         Builder builder = event.getBuilder();
         builder.addRecipe(
            Ingredient.of(new ItemLike[]{Items.PHANTOM_MEMBRANE}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.LUNAR_SCRAP.get()}),
            new ItemStack((ItemLike)CSItems.STARSTRUCK_SCRAP.get())
         );
         builder.addRecipe(
            Ingredient.of(new ItemLike[]{Items.PHANTOM_MEMBRANE}),
            Ingredient.of(new ItemLike[]{Items.FEATHER}),
            new ItemStack((ItemLike)CSItems.STARSTRUCK_FEATHER.get())
         );
      }
   }

   public static class CSModSetupEvents {
      @SubscribeEvent
      public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
         CSAttributes.modifyEntityAttributes(event);
      }

      @SubscribeEvent(priority = EventPriority.HIGHEST)
      public static void onRegistryCreatingEvent(NewRegistryEvent event) {
         event.register(CSVisualTypes.REGISTRY);
         event.register(CSPlayerAnimations.REGISTRY);
      }

      @SubscribeEvent
      public static void onSpawnPlacementRegisterEvent(RegisterSpawnPlacementsEvent event) {
         event.register(
            (EntityType)CSEntityTypes.STAR_MONOLITH.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, StarMonolith::canSpawn, Operation.OR
         );
      }

      @SubscribeEvent
      public static void onEntityAttributeCreationEvent(EntityAttributeCreationEvent event) {
         event.put((EntityType)CSEntityTypes.RAINFALL_TURRET.get(), RainfallTurret.createAttributes().build());
         event.put((EntityType)CSEntityTypes.STAR_MONOLITH.get(), StarMonolith.createAttributes().build());
         event.put((EntityType)CSEntityTypes.TRAVERSER.get(), Traverser.createAttributes().build());
         event.put((EntityType)CSEntityTypes.VEILGUARD.get(), Veilguard.createAttributes().build());
         event.put((EntityType)CSEntityTypes.TEMPEST.get(), TempestBoss.createAttributes().build());
      }

      @SubscribeEvent
      public static void onGatherDataEvent(GatherDataEvent event) {
         DataGenerator dataGenerator = event.getGenerator();
         ExistingFileHelper efh = event.getExistingFileHelper();
         PackOutput output = event.getGenerator().getPackOutput();
         CompletableFuture<Provider> lookup = event.getLookupProvider();
         dataGenerator.addProvider(event.includeServer(), new CSLootTableProvider(output, lookup));
         dataGenerator.addProvider(event.includeServer(), new CSBlockstateProvider(output, efh));
         dataGenerator.addProvider(event.includeServer(), new CSItemModelProvider(output, efh));
         dataGenerator.addProvider(event.includeServer(), new CSRecipeProvider(output, lookup));
         dataGenerator.addProvider(event.includeServer(), new CSAdvancementProvider(output, lookup, efh));
         BlockHandler blockTagProvider = new BlockHandler(output, lookup, efh);
         dataGenerator.addProvider(event.includeServer(), blockTagProvider);
         dataGenerator.addProvider(event.includeServer(), new ItemHandler(output, lookup, blockTagProvider.contentsGetter(), efh));
         dataGenerator.addProvider(event.includeServer(), new EntityTypeHandler(output, lookup, efh));
         dataGenerator.addProvider(event.includeServer(), new BiomeHandler(output, lookup, efh));
         dataGenerator.addProvider(event.includeServer(), new StructureHandler(output, lookup, efh));
         dataGenerator.addProvider(event.includeServer(), new CSBetterCombatProvider(output));
         dataGenerator.addProvider(event.includeServer(), new CSGlobalLootModifiersProvider(output, lookup));
         otherProviders(output, lookup, efh).forEach(provider -> dataGenerator.addProvider(event.includeServer(), provider));
      }

      public static List<DataProvider> otherProviders(PackOutput output, CompletableFuture<Provider> lookup, ExistingFileHelper efh) {
         RegistrySetBuilder builder = new RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, CSDamageTypeProvider::bootstrap)
            .add(Registries.ENCHANTMENT, CSEnchantments::bootstrap)
            .add(Registries.CONFIGURED_FEATURE, ConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, PlacedFeatures::bootstrap)
            .add(Registries.STRUCTURE, Structures::bootstrap)
            .add(Registries.STRUCTURE_SET, StructureSets::bootstrap)
            .add(Keys.STRUCTURE_MODIFIERS, StructureModifiers::bootstrap)
            .add(Keys.BIOME_MODIFIERS, ctx -> {
               BiomeModifiers.bootstrap(ctx);
               org.thecelestialworkshop.celestisynth.datagen.providers.CSMobSpawnProvider.BiomeModifiers.bootstrap(ctx);
            });
         return List.of(
            new DatapackBuiltinEntriesProvider(output, lookup, builder, Set.of("celestisynth")),
            new DamageTypeHandler(output, lookup.thenApply(provider -> append(provider, builder)), efh)
         );
      }

      private static Provider append(Provider provider, RegistrySetBuilder builder) {
         Factory cloners = new Factory();
         DataPackRegistriesHooks.getDataPackRegistriesWithDimensions().forEach(data -> data.runWithArguments(cloners::addCodec));
         return builder.buildPatch(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), provider, cloners).full();
      }
   }
}
