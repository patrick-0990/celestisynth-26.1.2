package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

public class CSTags {
   public static void init() {
      CSTags.Biomes.init();
      CSTags.Blocks.init();
      CSTags.Items.init();
      CSTags.EntityTypes.init();
      CSTags.DamageTypes.init();
      CSTags.Structures.init();
   }

   public static class Biomes {
      public static final TagKey<Biome> HAS_WINTEREIS_CLUSTER = tag("has_structure/has_wintereis_cluster");

      private static void init() {
      }

      private static TagKey<Biome> tag(String name) {
         return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }

   public static class Blocks {
      public static final TagKey<Block> NEEDS_CELESTIAL_TOOL = tag("needs_celestial_tool");
      public static final TagKey<Block> INCORRECT_FOR_CELESTIAL_TOOL = tag("incorrect_for_celestial_tool");

      private static void init() {
      }

      private static TagKey<Block> tag(String name) {
         return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }

   public static class DamageTypes {
      public static final TagKey<DamageType> IS_CELESTIAL_ATTACK = tag("is_celestial_attack");
      public static final TagKey<DamageType> PIERCES_THROUGH_ALL = tag("pierces_through_all");

      private static void init() {
      }

      private static TagKey<DamageType> tag(String name) {
         return TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }

   public static class EntityTypes {
      public static final TagKey<EntityType<?>> FROSTBOUND_SENSITIVE = tag("frostbound_sensitive");

      private static void init() {
      }

      private static TagKey<EntityType<?>> tag(String name) {
         return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }

   public static class Items {
      public static final TagKey<Item> CELESTIAL_CORE_BASES = tag("celestial_core_bases");
      public static final TagKey<Item> BLOOD_RUNE_ACTIVATOR = tag("blood_rune_activator");
      public static final TagKey<Item> CELESTIAL_TOOL_MATERIALS = tag("celestial_tool_materials");
      public static final TagKey<Item> REPAIRS_SOLAR_CRYSTAL_ARMOR = tag("repairs_solar_crystal_armor");
      public static final TagKey<Item> REPAIRS_LUNAR_STONE_ARMOR = tag("repairs_lunar_stone_armor");

      private static void init() {
      }

      private static TagKey<Item> tag(String name) {
         return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }

   public static class Structures {
      public static final TagKey<Structure> NETHER_MONOLITH_SPAWN = tag("nether_monolith_spawn");

      private static void init() {
      }

      private static TagKey<Structure> tag(String name) {
         return TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("celestisynth", name));
      }
   }
}
