package org.thecelestialworkshop.celestisynth.datagen.providers.loot;

import java.util.Set;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSLootTableProvider;

public class CSBlockLoot extends BlockLootSubProvider {
   public CSBlockLoot(Provider registries) {
      super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
   }

   protected void generate() {
      this.dropSelf((Block)CSBlocks.CELESTIAL_CRAFTING_TABLE.get());
      this.dropSelf((Block)CSBlocks.STARLIT_FACTORY.get());
      this.dropSelf((Block)CSBlocks.LUNAR_STONE.get());
      this.dropSelf((Block)CSBlocks.SOLAR_CRYSTAL.get());
      this.dropSelf((Block)CSBlocks.ZEPHYR_DEPOSIT.get());
      this.add((Block)CSBlocks.WINTEREIS.get(), this::createWintereisDrops);
   }

   protected Iterable<Block> getKnownBlocks() {
      return CSLootTableProvider.<Block>knownSet(BuiltInRegistries.BLOCK);
   }

   protected Builder createWintereisDrops(Block pBlock) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(pBlock).when(this.hasSilkTouch()))
                     .otherwise(
                        LootItem.lootTableItem((ItemLike)CSItems.WINTEREIS_SHARD.get())
                           .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F)))
                     )
               )
               .when(ExplosionCondition.survivesExplosion())
         );
   }
}
