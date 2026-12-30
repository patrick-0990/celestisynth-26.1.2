package org.thecelestialworkshop.celestisynth.common.registry;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTable;
import org.thecelestialworkshop.celestisynth.common.block.SolarCrystalBlock;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlock;
import org.thecelestialworkshop.celestisynth.common.item.misc.StarlitFactoryBlockItem;

public class CSBlocks {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("celestisynth");
   public static final DeferredBlock<Block> SOLAR_CRYSTAL = registerBlock(
      "solar_crystal",
      () -> new SolarCrystalBlock(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.GLASS)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.GLASS)
            .requiresCorrectToolForDrops()
            .strength(3.0F, 9.0F)
            .forceSolidOn()
            .noOcclusion()
            .emissiveRendering((a, b, c) -> true)
            .lightLevel(a -> 15)
      )
   );
   public static final DeferredBlock<Block> LUNAR_STONE = registerBlock(
      "lunar_stone",
      () -> new Block(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.DEEPSLATE)
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops()
            .strength(4.0F, 9.0F)
            .lightLevel(a -> 3)
      )
   );
   public static final DeferredBlock<Block> ZEPHYR_DEPOSIT = registerBlock(
      "zephyr_deposit",
      () -> new Block(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.DEEPSLATE)
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .sound(SoundType.GILDED_BLACKSTONE)
            .requiresCorrectToolForDrops()
            .strength(60.5F, 9.0F)
            .lightLevel(a -> 3)
      )
   );
   public static final DeferredBlock<Block> WINTEREIS = registerBlock(
      "wintereis",
      () -> new Block(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.ICE)
            .mapColor(MapColor.COLOR_LIGHT_BLUE)
            .sound(SoundType.AMETHYST)
            .requiresCorrectToolForDrops()
            .friction(0.7F)
            .strength(55.0F, 8.0F)
            .lightLevel(a -> 3)
      )
   );
   public static final DeferredBlock<Block> CELESTIAL_CRAFTING_TABLE = registerBlock(
      "celestial_crafting_table",
      () -> new CelestialCraftingTable(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.ANVIL)
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion()
            .requiresCorrectToolForDrops()
            .strength(60.5F, 9.0F)
            .lightLevel(a -> 7)
      )
   );
   public static final DeferredBlock<Block> STARLIT_FACTORY = registerStarlitFactoryBlockItem(
      "starlit_factory",
      () -> new StarlitFactoryBlock(
         Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.ANVIL)
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion()
            .requiresCorrectToolForDrops()
            .strength(60.5F, 9.0F)
            .lightLevel(a -> 7)
      )
   );

   private static <T extends Block> DeferredBlock<T> registerStarlitFactoryBlockItem(String name, Supplier<T> block) {
      DeferredBlock<T> toReturn = BLOCKS.register(name, block);
      CSItems.ITEMS
         .register(
            name,
            () -> new StarlitFactoryBlockItem(
               (Block)toReturn.get(), new net.minecraft.world.item.Item.Properties().fireResistant().rarity(CSRarityTypes.celestial())
            )
         );
      return toReturn;
   }

   private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
      DeferredBlock<T> toReturn = BLOCKS.register(name, block);
      registerBlockItem(name, toReturn);
      return toReturn;
   }

   private static <T extends Block> DeferredItem<Item> registerBlockItem(String name, DeferredBlock<T> block) {
      return CSItems.ITEMS.register(name, () -> new BlockItem((Block)block.get(), new net.minecraft.world.item.Item.Properties()));
   }
}
