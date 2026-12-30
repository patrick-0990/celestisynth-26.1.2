package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.StructureTagsProvider;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.neoforged.neoforge.common.Tags.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.Biomes;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.DamageTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.EntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.Items;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.Structures;

public class CSTagsProvider {
   public static class BiomeHandler extends BiomeTagsProvider {
      public BiomeHandler(PackOutput pOutput, CompletableFuture<Provider> pProvider, @Nullable ExistingFileHelper existingFileHelper) {
         super(pOutput, pProvider, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(Biomes.HAS_WINTEREIS_CLUSTER).addTag(BiomeTags.IS_END);
      }
   }

   public static class BlockHandler extends BlockTagsProvider {
      public BlockHandler(PackOutput output, CompletableFuture<Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
         super(output, lookupProvider, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add((Block)CSBlocks.SOLAR_CRYSTAL.get())
            .add((Block)CSBlocks.LUNAR_STONE.get())
            .add((Block)CSBlocks.ZEPHYR_DEPOSIT.get())
            .add((Block)CSBlocks.WINTEREIS.get())
            .add((Block)CSBlocks.CELESTIAL_CRAFTING_TABLE.get())
            .add((Block)CSBlocks.STARLIT_FACTORY.get());
         this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
            .add((Block)CSBlocks.SOLAR_CRYSTAL.get())
            .add((Block)CSBlocks.LUNAR_STONE.get())
            .add((Block)CSBlocks.WINTEREIS.get())
            .add((Block)CSBlocks.CELESTIAL_CRAFTING_TABLE.get())
            .add((Block)CSBlocks.STARLIT_FACTORY.get());
         this.tag(Blocks.NEEDS_NETHERITE_TOOL).add((Block)CSBlocks.ZEPHYR_DEPOSIT.get());
         this.tag(org.thecelestialworkshop.celestisynth.common.registry.CSTags.Blocks.INCORRECT_FOR_CELESTIAL_TOOL)
            .addTag(BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
      }
   }

   public static class DamageTypeHandler extends DamageTypeTagsProvider {
      public DamageTypeHandler(PackOutput pOutput, CompletableFuture<Provider> pLookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
         super(pOutput, pLookupProvider, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(DamageTypes.IS_CELESTIAL_ATTACK)
            .add(CSDamageTypes.BASIC_PLAYER_ATTACK)
            .add(CSDamageTypes.RAPID_PLAYER_ATTACK)
            .add(CSDamageTypes.BASIC_PLAYER_ATTACK_NOKB)
            .add(CSDamageTypes.RAPID_PLAYER_ATTACK_NOKB);
         this.tag(DamageTypes.PIERCES_THROUGH_ALL).add(CSDamageTypes.ERASURE);
         this.tag(DamageTypeTags.BYPASSES_COOLDOWN).add(CSDamageTypes.RAPID_PLAYER_ATTACK).add(CSDamageTypes.PULSATION);
         this.tag(DamageTypeTags.BYPASSES_ARMOR).add(CSDamageTypes.ERASURE).addTag(DamageTypes.PIERCES_THROUGH_ALL);
         this.tag(DamageTypeTags.BYPASSES_SHIELD).add(CSDamageTypes.ERASURE).addTag(DamageTypes.PIERCES_THROUGH_ALL);
         this.tag(DamageTypeTags.BYPASSES_INVULNERABILITY).add(CSDamageTypes.ERASURE).addTag(DamageTypes.PIERCES_THROUGH_ALL);
      }
   }

   public static class EntityTypeHandler extends EntityTypeTagsProvider {
      public EntityTypeHandler(PackOutput pOutput, CompletableFuture<Provider> pLookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
         super(pOutput, pLookupProvider, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(EntityTypes.FROSTBOUND_SENSITIVE)
            .add(new EntityType[]{EntityType.BLAZE, EntityType.GHAST, EntityType.MAGMA_CUBE})
            .addOptional(ResourceLocation.fromNamespaceAndPath("cataclysm", "ignited_revenant"))
            .addOptional(ResourceLocation.fromNamespaceAndPath("cataclysm", "ignis"))
            .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "fire_dragon"));
      }
   }

   public static class ItemHandler extends ItemTagsProvider {
      public ItemHandler(
         PackOutput pOutput,
         CompletableFuture<Provider> pLookupProvider,
         CompletableFuture<TagLookup<Block>> pBlockTags,
         @Nullable ExistingFileHelper existingFileHelper
      ) {
         super(pOutput, pLookupProvider, pBlockTags, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(Items.CELESTIAL_CORE_BASES)
            .add(net.minecraft.world.item.Items.HEART_OF_THE_SEA)
            .add(net.minecraft.world.item.Items.NETHER_STAR)
            .add(net.minecraft.world.item.Items.END_CRYSTAL);
         this.tag(Items.BLOOD_RUNE_ACTIVATOR).add((Item)CSItems.CRISMSON_PIECE.get()).add(net.minecraft.world.item.Items.NETHER_WART);
         Item[] blades = new Item[]{
            (Item)CSItems.SOLARIS.get(),
            (Item)CSItems.CRESCENTIA.get(),
            (Item)CSItems.BREEZEBREAKER.get(),
            (Item)CSItems.AQUAFLORA.get(),
            (Item)CSItems.FROSTBOUND.get(),
            (Item)CSItems.KERES.get()
         };
         Item[] helmets = new Item[]{(Item)CSItems.SOLAR_CRYSTAL_HELMET.get(), (Item)CSItems.LUNAR_STONE_HELMET.get()};
         Item[] chestplates = new Item[]{(Item)CSItems.SOLAR_CRYSTAL_CHESTPLATE.get(), (Item)CSItems.LUNAR_STONE_CHESTPLATE.get()};
         Item[] leggings = new Item[]{(Item)CSItems.SOLAR_CRYSTAL_LEGGINGS.get(), (Item)CSItems.LUNAR_STONE_LEGGINGS.get()};
         Item[] boots = new Item[]{(Item)CSItems.SOLAR_CRYSTAL_BOOTS.get(), (Item)CSItems.LUNAR_STONE_BOOTS.get()};
         Item axe = (Item)CSItems.POLTERGEIST.get();
         Item bow = (Item)CSItems.RAINFALL_SERENITY.get();
         this.tag(ItemTags.SWORD_ENCHANTABLE).add(blades);
         this.tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(blades).add(axe);
         this.tag(ItemTags.MINING_ENCHANTABLE).add(axe);
         this.tag(ItemTags.MINING_LOOT_ENCHANTABLE).add(axe);
         this.tag(ItemTags.BOW_ENCHANTABLE).add(bow);
         this.tag(ItemTags.CROSSBOW_ENCHANTABLE).add(bow);
         this.tag(ItemTags.HEAD_ARMOR_ENCHANTABLE).add(helmets);
         this.tag(ItemTags.CHEST_ARMOR_ENCHANTABLE).add(chestplates);
         this.tag(ItemTags.LEG_ARMOR_ENCHANTABLE).add(leggings);
         this.tag(ItemTags.FOOT_ARMOR_ENCHANTABLE).add(boots);
         this.tag(ItemTags.EQUIPPABLE_ENCHANTABLE).add(helmets).add(chestplates).add(leggings).add(boots);
         this.tag(ItemTags.DURABILITY_ENCHANTABLE).add(blades).add(axe).add(bow).add(helmets).add(chestplates).add(leggings).add(boots);
      }
   }

   public static class StructureHandler extends StructureTagsProvider {
      public StructureHandler(PackOutput pOutput, CompletableFuture<Provider> pProvider, @Nullable ExistingFileHelper existingFileHelper) {
         super(pOutput, pProvider, "celestisynth", existingFileHelper);
      }

      protected void addTags(Provider pProvider) {
         this.tag(Structures.NETHER_MONOLITH_SPAWN)
            .add(BuiltinStructures.FORTRESS)
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("betterfortresses", "better_fortresses"));
      }
   }
}
