package org.thecelestialworkshop.celestisynth.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SolarCrystalBlock extends Block implements SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
   protected final VoxelShape northAabb;
   protected final VoxelShape southAabb;
   protected final VoxelShape eastAabb;
   protected final VoxelShape westAabb;
   protected final VoxelShape upAabb;
   protected final VoxelShape downAabb;

   public SolarCrystalBlock(Properties properties) {
      super(properties);
      int pOffset = 3;
      int pSize = 7;
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false)).setValue(FACING, Direction.UP));
      this.upAabb = Block.box(pOffset, 0.0, pOffset, 16 - pOffset, pSize, 16 - pOffset);
      this.downAabb = Block.box(pOffset, 16 - pSize, pOffset, 16 - pOffset, 16.0, 16 - pOffset);
      this.northAabb = Block.box(pOffset, pOffset, 16 - pSize, 16 - pOffset, 16 - pOffset, 16.0);
      this.southAabb = Block.box(pOffset, pOffset, 0.0, 16 - pOffset, 16 - pOffset, pSize);
      this.eastAabb = Block.box(0.0, pOffset, pOffset, pSize, 16 - pOffset, 16 - pOffset);
      this.westAabb = Block.box(16 - pSize, pOffset, pOffset, 16.0, 16 - pOffset, 16 - pOffset);
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      Direction direction = (Direction)pState.getValue(FACING);

      return switch (direction) {
         case NORTH -> this.northAabb;
         case SOUTH -> this.southAabb;
         case EAST -> this.eastAabb;
         case WEST -> this.westAabb;
         case DOWN -> this.downAabb;
         default -> this.upAabb;
      };
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction direction = (Direction)state.getValue(FACING);
      BlockPos blockpos = pos.relative(direction.getOpposite());
      return level.getBlockState(blockpos).isFaceSturdy(level, blockpos, direction);
   }

   @Override
   protected BlockState updateShape(
      BlockState pState,
      LevelReader pLevel,
      ScheduledTickAccess pTicks,
      BlockPos pPos,
      Direction pDirection,
      BlockPos pNeighborPos,
      BlockState pNeighborState,
      RandomSource pRandom
   ) {
      if ((Boolean)pState.getValue(WATERLOGGED)) {
         pTicks.scheduleTick(pPos, Fluids.WATER, Fluids.WATER.getTickDelay(pLevel));
      }

      return pDirection == ((Direction)pState.getValue(FACING)).getOpposite() && !pState.canSurvive(pLevel, pPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(pState, pLevel, pTicks, pPos, pDirection, pNeighborPos, pNeighborState, pRandom);
   }

   public void onProjectileHit(Level pLevel, BlockState pState, BlockHitResult pHit, Projectile pProjectile) {
      BlockPos blockpos = pHit.getBlockPos();
      this.destroy(pLevel, blockpos, pState);
   }

   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack stack) {
      super.playerDestroy(level, player, pos, state, blockEntity, stack);
      if (level.getRandom().nextInt(5) == 0) {
         level.explode(null, pos.getX(), pos.getY(), pos.getZ(), 2.0F, ExplosionInteraction.NONE);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      LevelReader levelaccessor = pContext.getLevel();
      BlockPos blockpos = pContext.getClickedPos();
      return (BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, levelaccessor.getFluidState(blockpos).getType() == Fluids.WATER))
         .setValue(FACING, pContext.getClickedFace());
   }

   public BlockState rotate(BlockState pState, Rotation pRotation) {
      return (BlockState)pState.setValue(FACING, pRotation.rotate((Direction)pState.getValue(FACING)));
   }

   public BlockState mirror(BlockState pState, Mirror pMirror) {
      return pState.rotate(pMirror.getRotation((Direction)pState.getValue(FACING)));
   }

   public FluidState getFluidState(BlockState pState) {
      return pState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(pState);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      pBuilder.add(new Property[]{WATERLOGGED, FACING});
   }
}
