package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.thecelestialworkshop.celestisynth.datagen.providers.loot.CSBlockLoot;
import org.thecelestialworkshop.celestisynth.datagen.providers.loot.CSChestLoot;
import org.thecelestialworkshop.celestisynth.datagen.providers.loot.CSEntityLoot;

public class CSLootTableProvider extends LootTableProvider {
   public CSLootTableProvider(PackOutput pOutput, CompletableFuture<Provider> registries) {
      super(
         pOutput,
         Set.of(),
         List.of(
            new SubProviderEntry(CSBlockLoot::new, LootContextParamSets.BLOCK),
            new SubProviderEntry(provider -> new CSChestLoot(), LootContextParamSets.CHEST),
            new SubProviderEntry(CSEntityLoot::new, LootContextParamSets.ENTITY)
         ),
         registries
      );
   }

   public static <T> Set<T> knownSet(Registry<T> registry) {
      return (Set<T>)StreamSupport.stream(registry.spliterator(), false)
         .filter(entry -> Optional.ofNullable(registry.getKey(entry)).filter(key -> key.getNamespace().equals("celestisynth")).isPresent())
         .collect(Collectors.toSet());
   }
}
