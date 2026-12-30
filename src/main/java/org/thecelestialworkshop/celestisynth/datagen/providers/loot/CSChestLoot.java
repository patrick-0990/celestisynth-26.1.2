package org.thecelestialworkshop.celestisynth.datagen.providers.loot;

import java.util.function.BiConsumer;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSLootTables;

public class CSChestLoot implements LootTableSubProvider {
   public void generate(BiConsumer<ResourceKey<LootTable>, Builder> pOutput) {
      pOutput.accept(
         CSLootTables.UNDERGROUND_DUNGEONS.key,
         LootTable.lootTable()
            .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1.0F, 3.0F)).add(LootItem.lootTableItem((ItemLike)CSBlocks.LUNAR_STONE.get())))
      );
      pOutput.accept(
         CSLootTables.VANILLA_NETHER_STRUCTURES.key,
         LootTable.lootTable()
            .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3.0F, 6.0F)).add(LootItem.lootTableItem((ItemLike)CSBlocks.SOLAR_CRYSTAL.get())))
      );
   }
}
