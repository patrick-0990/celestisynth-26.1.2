package org.thecelestialworkshop.celestisynth.common.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlockEntityTypes;

public class CelestialCraftingTable extends Block implements EntityBlock {
   public CelestialCraftingTable(Properties pProperties) {
      super(pProperties);
   }

   public InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
      if (pLevel.isClientSide()) {
         pPlayer.sendSystemMessage(Component.translatable("block.celestisynth.no_more_celestial_workbench").withStyle(ChatFormatting.RED));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public RenderShape getRenderShape(BlockState state) {
      // ENTITYBLOCK_ANIMATED was removed in 1.21.4: the GeckoLib block entity renderer draws the block.
      return RenderShape.INVISIBLE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return CSBlockEntityTypes.CELESTIAL_CRAFTING_TABLE_TILE.get().create(pPos, pState);
   }
}
