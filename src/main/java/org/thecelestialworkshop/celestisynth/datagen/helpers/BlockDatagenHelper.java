package org.thecelestialworkshop.celestisynth.datagen.helpers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public class BlockDatagenHelper {
   public static final ResourceLocation RENDER_TYPE_CUTOUT = ResourceLocation.parse("cutout");
   public static final ResourceLocation RENDER_TYPE_TRANSLUCENT = ResourceLocation.parse("translucent");
   private final BlockStateProvider state;
   private final BlockModelProvider model;

   public BlockDatagenHelper(BlockModelProvider modelProvider, BlockStateProvider stateProvider) {
      this.state = stateProvider;
      this.model = modelProvider;
   }

   public void cubeAll(Block block) {
      this.baseModel(block, (BlockModelBuilder)this.model.cubeAll(name(block), csLoc(name(block))));
   }

   public void cubeAll(Block block, ResourceLocation renderType) {
      this.baseModel(block, (BlockModelBuilder)((BlockModelBuilder)this.model.cubeAll(name(block), csLoc(name(block)))).renderType(renderType));
   }

   public void crossRotatable(Block block, ResourceLocation renderType) {
      this.state.directionalBlock(block, ((BlockModelBuilder)this.model.cross(name(block), csLoc(name(block)))).renderType(renderType));
   }

   public void baseModel(Block block, BlockModelBuilder model) {
      this.state.getVariantBuilder(block).partialState().setModels(new ConfiguredModel[]{new ConfiguredModel(model)});
   }

   public static ResourceLocation key(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block);
   }

   public static String name(Block block) {
      return key(block).getPath();
   }

   public static ResourceLocation csLoc(String name) {
      return Celestisynth.prefix("block/" + name);
   }
}
