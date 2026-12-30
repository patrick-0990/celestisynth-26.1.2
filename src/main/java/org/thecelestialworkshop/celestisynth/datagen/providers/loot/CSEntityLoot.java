package org.thecelestialworkshop.celestisynth.datagen.providers.loot;

import java.util.stream.Stream;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSLootTableProvider;

public class CSEntityLoot extends EntityLootSubProvider {
   public CSEntityLoot(Provider registries) {
      super(FeatureFlags.REGISTRY.allFlags(), registries);
   }

   public void generate() {
      this.add((EntityType)CSEntityTypes.TEMPEST.get(), LootTable.lootTable());
      this.add((EntityType)CSEntityTypes.STAR_MONOLITH.get(), LootTable.lootTable());
      this.add(
         (EntityType)CSEntityTypes.TRAVERSER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)CSItems.CRISMSON_PIECE.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
            )
      );
      this.add((EntityType)CSEntityTypes.VEILGUARD.get(), LootTable.lootTable());
   }

   protected Stream<EntityType<?>> getKnownEntityTypes() {
      return CSLootTableProvider.knownSet(BuiltInRegistries.ENTITY_TYPE).stream();
   }
}
