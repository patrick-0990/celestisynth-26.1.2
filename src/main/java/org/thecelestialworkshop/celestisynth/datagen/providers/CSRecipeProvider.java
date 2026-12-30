package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryRecipeBuilder;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;

public class CSRecipeProvider extends RecipeProvider {
   protected CSRecipeProvider(Provider registries, RecipeOutput output) {
      super(registries, output);
   }

   /** Since 1.21.2 a Runner is the DataProvider; it creates the RecipeProvider with the lookup and output. */
   public static class Runner extends RecipeProvider.Runner {
      public Runner(PackOutput output, CompletableFuture<Provider> registries) {
         super(output, registries);
      }

      @Override
      protected RecipeProvider createRecipeProvider(Provider registries, RecipeOutput output) {
         return new CSRecipeProvider(registries, output);
      }

      @Override
      public String getName() {
         return "Celestisynth Recipes";
      }
   }

   public Criterion<TriggerInstance> hasItem(ItemLike item) {
      return has(item);
   }

   public ResourceKey<Recipe<?>> modLoc(String path) {
      return ResourceKey.create(Registries.RECIPE, Celestisynth.prefix(path));
   }

   @Override
   protected void buildRecipes() {
      RecipeOutput consumer = this.output;
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, (ItemLike)CSItems.CELESTIAL_CORE.get())
         .pattern(" x ")
         .pattern("xyx")
         .pattern(" x ")
         .define('x', Ingredient.of(new ItemLike[]{Items.AMETHYST_SHARD}))
         .define('y', this.tag(this.csItemTag("celestial_core_bases")))
         .unlockedBy("has_item", has(Items.AMETHYST_SHARD))
         .save(consumer, this.modLoc("celestial_core"));
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, (ItemLike)CSItems.CELESTIAL_CORE.get())
         .pattern(" x ")
         .pattern("xyx")
         .pattern(" x ")
         .define('x', Ingredient.of(new ItemLike[]{Items.AMETHYST_SHARD}))
         .define('y', Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE_HEATED.get()}))
         .unlockedBy("has_item", has((ItemLike)CSItems.CELESTIAL_CORE_HEATED.get()))
         .save(consumer, this.modLoc("celestial_core_dupe"));
      SimpleCookingRecipeBuilder.smelting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE.get()}),
            RecipeCategory.MISC, CookingBookCategory.MISC,
            (ItemLike)CSItems.CELESTIAL_CORE_HEATED.get(),
            0.25F,
            600
         )
         .unlockedBy("has_item", has((ItemLike)CSItems.CELESTIAL_CORE.get()))
         .save(consumer, this.modLoc("celestial_core_smelting"));
      SimpleCookingRecipeBuilder.blasting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE.get()}),
            RecipeCategory.MISC, CookingBookCategory.MISC,
            (ItemLike)CSItems.CELESTIAL_CORE_HEATED.get(),
            0.45F,
            300
         )
         .unlockedBy("has_item", has((ItemLike)CSItems.CELESTIAL_CORE.get()))
         .save(consumer, this.modLoc("celestial_core_blasting"));
      SmithingTransformRecipeBuilder.smithing(
            Ingredient.of(new ItemLike[]{Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE}),
            Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT}),
            Ingredient.of(new ItemLike[]{Items.GHAST_TEAR}),
            RecipeCategory.MISC,
            (Item)CSItems.SUPERNAL_NETHERITE_INGOT.get()
         )
         .unlocks("has_item", has(Items.NETHERITE_INGOT))
         .save(consumer, this.modLoc("supernal_netherite_ingot_smithing"));
      SmithingTransformRecipeBuilder.smithing(
            Ingredient.of(new ItemLike[]{Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE}),
            Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE.get()}),
            RecipeCategory.MISC,
            (Item)CSItems.SUPERNAL_NETHERITE_INGOT.get()
         )
         .unlocks("has_item", has(Items.NETHERITE_INGOT))
         .save(consumer, this.modLoc("supernal_netherite_ingot_smithing_from_core"));
      SimpleCookingRecipeBuilder.smelting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            RecipeCategory.MISC, CookingBookCategory.MISC,
            (ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get(),
            0.6F,
            1000
         )
         .unlockedBy("has_item", has((ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()))
         .save(consumer, this.modLoc("celestial_netherite_ingot_smelting"));
      SimpleCookingRecipeBuilder.blasting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            RecipeCategory.MISC, CookingBookCategory.MISC,
            (ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get(),
            0.75F,
            500
         )
         .unlockedBy("has_item", has((ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()))
         .save(consumer, this.modLoc("celestial_netherite_ingot_blasting"));
      ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.DECORATIONS, (ItemLike)CSBlocks.STARLIT_FACTORY.get())
         .requires((ItemLike)CSBlocks.CELESTIAL_CRAFTING_TABLE.get())
         .unlockedBy("has_item", has(Blocks.CRAFTING_TABLE))
         .save(consumer, this.modLoc("starlit_factory_update_fix"));
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.DECORATIONS, (ItemLike)CSBlocks.STARLIT_FACTORY.get())
         .pattern("ini")
         .pattern("scb")
         .pattern("ooo")
         .define('n', Ingredient.of(new ItemLike[]{Items.IRON_BLOCK}))
         .define('i', Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()}))
         .define('c', Ingredient.of(new ItemLike[]{Items.CRAFTING_TABLE}))
         .define('b', Ingredient.of(new ItemLike[]{Items.BLAST_FURNACE}))
         .define('s', Ingredient.of(new ItemLike[]{Items.SMITHING_TABLE}))
         .define('o', Ingredient.of(new ItemLike[]{Items.OBSIDIAN}))
         .unlockedBy("has_item", has((ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()))
         .save(consumer, this.modLoc("starlit_factory"));
      SimpleCookingRecipeBuilder.smelting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.LUNAR_STONE.get()}), RecipeCategory.MISC, CookingBookCategory.MISC, (ItemLike)CSItems.LUNAR_SCRAP.get(), 0.15F, 200
         )
         .unlockedBy("has_item", has((ItemLike)CSBlocks.LUNAR_STONE.get()))
         .save(consumer, this.modLoc("lunar_scrap_smelting"));
      SimpleCookingRecipeBuilder.blasting(
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.LUNAR_STONE.get()}), RecipeCategory.MISC, CookingBookCategory.MISC, (ItemLike)CSItems.LUNAR_SCRAP.get(), 0.2F, 100
         )
         .unlockedBy("has_item", has((ItemLike)CSBlocks.LUNAR_STONE.get()))
         .save(consumer, this.modLoc("lunar_scrap_blasting"));
      ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, (ItemLike)CSItems.EYEBOMINATION.get())
         .requires(Items.ENDER_EYE, 4)
         .requires(Items.BLAZE_POWDER)
         .unlockedBy("has_item", has(Items.ENDER_EYE))
         .save(consumer, this.modLoc("eyebomination"));
      this.armorSetWithGold(
         consumer,
         CSBlocks.SOLAR_CRYSTAL,
         CSItems.SOLAR_CRYSTAL_HELMET,
         CSItems.SOLAR_CRYSTAL_CHESTPLATE,
         CSItems.SOLAR_CRYSTAL_LEGGINGS,
         CSItems.SOLAR_CRYSTAL_BOOTS
      );
      this.armorSetWithGold(
         consumer, CSBlocks.LUNAR_STONE, CSItems.LUNAR_STONE_HELMET, CSItems.LUNAR_STONE_CHESTPLATE, CSItems.LUNAR_STONE_LEGGINGS, CSItems.LUNAR_STONE_BOOTS
      );
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.SOLAR_CRYSTAL.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.SOLAR_CRYSTAL.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.IRON_SWORD}),
            Ingredient.of(new ItemLike[]{Items.FIRE_CHARGE}),
            Ingredient.of(new ItemLike[]{Items.BLAZE_ROD}),
            (ItemLike)CSItems.SOLARIS.get(),
            500
         )
         .save(consumer, this.modLoc("solaris"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.LUNAR_SCRAP.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.LUNAR_SCRAP.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.TRIDENT}),
            Ingredient.of(new ItemLike[]{Items.IRON_INGOT}),
            Ingredient.of(new ItemLike[]{Items.IRON_INGOT}),
            (ItemLike)CSItems.CRESCENTIA.get(),
            500
         )
         .save(consumer, this.modLoc("crescentia"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.ZEPHYR_DEPOSIT.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.ZEPHYR_DEPOSIT.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.GHAST_TEAR}),
            Ingredient.of(new ItemLike[]{Items.GOLD_INGOT}),
            Ingredient.of(new ItemLike[]{Items.IRON_INGOT}),
            (ItemLike)CSItems.BREEZEBREAKER.get(),
            700
         )
         .save(consumer, this.modLoc("breezebreaker"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.EYEBOMINATION.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.EYEBOMINATION.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.ANVIL}),
            Ingredient.of(new ItemLike[]{Items.ANVIL}),
            Ingredient.of(new ItemLike[]{Items.IRON_AXE}),
            (ItemLike)CSItems.POLTERGEIST.get(),
            700
         )
         .save(consumer, this.modLoc("poltergeist"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            this.tag(ItemTags.FLOWERS),
            Ingredient.of(new ItemLike[]{Items.LILY_PAD}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.PEARLESCENT_FROGLIGHT}),
            Ingredient.of(new ItemLike[]{Items.OCHRE_FROGLIGHT}),
            Ingredient.of(new ItemLike[]{Items.VERDANT_FROGLIGHT}),
            (ItemLike)CSItems.AQUAFLORA.get(),
            400
         )
         .save(consumer, this.modLoc("aquaflora"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.STARSTRUCK_SCRAP.get()}),
            Ingredient.of(new ItemLike[]{Items.BOW}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.STARSTRUCK_FEATHER.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.STARSTRUCK_FEATHER.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.STARSTRUCK_SCRAP.get()}),
            (ItemLike)CSItems.RAINFALL_SERENITY.get(),
            825
         )
         .save(consumer, this.modLoc("rainfall_serenity"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.WINTEREIS_SHARD.get()}),
            Ingredient.of(new ItemLike[]{Items.DIAMOND_HOE}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.SUPERNAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.WINTEREIS_SHARD.get()}),
            Ingredient.of(new ItemLike[]{Items.BLUE_ICE}),
            Ingredient.of(new ItemLike[]{Items.PACKED_ICE}),
            (ItemLike)CSItems.FROSTBOUND.get(),
            400
         )
         .save(consumer, this.modLoc("frostbound"));
      StarlitFactoryRecipeBuilder.starlitFactory(
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CRISMSON_PIECE.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CRISMSON_PIECE.get()}),
            Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()}),
            Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT}),
            Ingredient.of(new ItemLike[]{Items.NETHER_WART_BLOCK}),
            Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT}),
            (ItemLike)CSItems.KERES.get(),
            800
         )
         .save(consumer, this.modLoc("keres"));
      // TODO(integration): Iron's Spells recipes (ISSItemUtil).
   }

   protected void armorSetWithGold(
      RecipeOutput consumer,
      DeferredHolder<?, ? extends ItemLike> material,
      DeferredHolder<?, ? extends ItemLike> helmet,
      DeferredHolder<?, ? extends ItemLike> chestplate,
      DeferredHolder<?, ? extends ItemLike> leggings,
      DeferredHolder<?, ? extends ItemLike> boots
   ) {
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, (ItemLike)helmet.get())
         .pattern("xgx")
         .pattern("x x")
         .define('x', Ingredient.of(new ItemLike[]{((ItemLike)material.get()).asItem()}))
         .define('g', Ingredient.of(new ItemLike[]{Items.GOLD_BLOCK}))
         .unlockedBy("has_item", has((ItemLike)material.get()))
         .save(consumer, this.modLoc(material.getId().getPath() + "_helmet"));
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, (ItemLike)chestplate.get())
         .pattern("x x")
         .pattern("xgx")
         .pattern("xxx")
         .define('x', Ingredient.of(new ItemLike[]{((ItemLike)material.get()).asItem()}))
         .define('g', Ingredient.of(new ItemLike[]{Items.GOLD_BLOCK}))
         .unlockedBy("has_item", has((ItemLike)material.get()))
         .save(consumer, this.modLoc(material.getId().getPath() + "_chestplate"));
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, (ItemLike)leggings.get())
         .pattern("xgx")
         .pattern("x x")
         .pattern("x x")
         .define('x', Ingredient.of(new ItemLike[]{((ItemLike)material.get()).asItem()}))
         .define('g', Ingredient.of(new ItemLike[]{Items.GOLD_BLOCK}))
         .unlockedBy("has_item", has((ItemLike)material.get()))
         .save(consumer, this.modLoc(material.getId().getPath() + "_leggings"));
      ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, (ItemLike)boots.get())
         .pattern("x x")
         .pattern("xgx")
         .define('x', Ingredient.of(new ItemLike[]{((ItemLike)material.get()).asItem()}))
         .define('g', Ingredient.of(new ItemLike[]{Items.GOLD_BLOCK}))
         .unlockedBy("has_item", has((ItemLike)material.get()))
         .save(consumer, this.modLoc(material.getId().getPath() + "_boots"));
   }

   public TagKey<Item> csItemTag(String name) {
      return TagKey.create(Registries.ITEM, Celestisynth.prefix(name));
   }
}
