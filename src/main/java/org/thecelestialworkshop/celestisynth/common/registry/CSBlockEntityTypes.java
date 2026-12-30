package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.common.block.CelestialCraftingTableBlockEntity;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;

public class CSBlockEntityTypes {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "celestisynth");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CelestialCraftingTableBlockEntity>> CELESTIAL_CRAFTING_TABLE_TILE = BLOCK_ENTITY_TYPES.register(
      "celestial_crafting_table",
      () -> Builder.of(CelestialCraftingTableBlockEntity::new, new Block[]{(Block)CSBlocks.CELESTIAL_CRAFTING_TABLE.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StarlitFactoryBlockEntity>> STARLIT_FACTORY_TILE = BLOCK_ENTITY_TYPES.register(
      "starlit_factory", () -> Builder.of(StarlitFactoryBlockEntity::new, new Block[]{(Block)CSBlocks.STARLIT_FACTORY.get()}).build(null)
   );
}
