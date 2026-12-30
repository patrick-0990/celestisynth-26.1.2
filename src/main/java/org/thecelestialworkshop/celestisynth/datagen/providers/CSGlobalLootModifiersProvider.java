package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import net.neoforged.neoforge.common.loot.LootTableIdCondition.Builder;
import org.thecelestialworkshop.celestisynth.common.registry.CSLootTables;
import org.thecelestialworkshop.celestisynth.datagen.helpers.MergeLootTablesModifier;

public class CSGlobalLootModifiersProvider extends GlobalLootModifierProvider {
   public CSGlobalLootModifiersProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "celestisynth");
   }

   protected void start() {
      this.add(
         "underground_dungeons_modifier",
         new MergeLootTablesModifier(
            new LootItemCondition[]{
               LocationCheck.checkLocation(net.minecraft.advancements.critereon.LocationPredicate.Builder.location().setDimension(Level.OVERWORLD)).build(),
               AnyOfCondition.anyOf(this.allValidDungeonTables()).build()
            },
            CSLootTables.UNDERGROUND_DUNGEONS.location
         ),
         new ICondition[0]
      );
      this.add(
         "nether_structures_modifier",
         new MergeLootTablesModifier(
            new LootItemCondition[]{
               LocationCheck.checkLocation(net.minecraft.advancements.critereon.LocationPredicate.Builder.location().setDimension(Level.NETHER)).build(),
               AnyOfCondition.anyOf(this.allValidNetherStructureTables()).build()
            },
            CSLootTables.VANILLA_NETHER_STRUCTURES.location
         ),
         new ICondition[0]
      );
   }

   public Builder[] allValidDungeonTables() {
      ArrayList<Builder> builderList = new ArrayList();
      builderList.add(this.lootId("chests/ancient_city"));
      builderList.add(this.lootId("chests/abandoned_mineshaft"));
      String modid = "betterdungeons";
      builderList.add(this.lootId(modid, "zombie_dungeon/chests/common"));
      builderList.add(this.lootId(modid, "skeleton_dungeon/chests/common"));
      builderList.add(this.lootId(modid, "spider_dungeon/chests/egg_room"));
      return (Builder[])builderList.toArray(new Builder[0]);
   }

   public Builder[] allValidNetherStructureTables() {
      ArrayList<Builder> builderList = new ArrayList();
      builderList.add(this.lootId("chests/nether_bridge"));
      builderList.add(this.lootId("chests/ruined_portal"));
      builderList.add(this.lootId("chests/bastion_bridge"));
      builderList.add(this.lootId("chests/bastion_hoglin_stable"));
      builderList.add(this.lootId("chests/bastion_other"));
      builderList.add(this.lootId("chests/bastion_treasure"));
      String ignoredModid = "";
      return (Builder[])builderList.toArray(new Builder[0]);
   }

   public Builder lootId(String location) {
      return LootTableIdCondition.builder(ResourceLocation.parse(location));
   }

   public Builder lootId(String modid, String location) {
      return LootTableIdCondition.builder(ResourceLocation.fromNamespaceAndPath(modid, location));
   }
}
