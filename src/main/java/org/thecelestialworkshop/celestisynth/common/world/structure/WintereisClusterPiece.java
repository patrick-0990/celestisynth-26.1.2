package org.thecelestialworkshop.celestisynth.common.world.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSStructures;

public class WintereisClusterPiece extends BlockPlacerPiece {
   public static final int CENTER_PIECE = 0;
   public static final int CONNECTOR_FOUR_WAY = 1;
   public static final int CONNECTOR_CORNER = 3;
   public static final int CONNECTOR_END = 4;
   public int type;

   public WintereisClusterPiece(RandomSource pRandom, BlockPos pos, Direction orientation, int type) {
      super((StructurePieceType)CSStructures.WINTEREIS_CLUSTER_PIECE.get(), pos.getX(), pos.getY(), pos.getZ(), 48, 48, 48, orientation);
      this.type = type;
   }

   public WintereisClusterPiece(CompoundTag pTag) {
      super((StructurePieceType)CSStructures.WINTEREIS_CLUSTER_PIECE.get(), pTag);
      this.type = pTag.getIntOr("Type", 0);
   }

   protected void addAdditionalSaveData(StructurePieceSerializationContext pContext, CompoundTag pTag) {
      super.addAdditionalSaveData(pContext, pTag);
      pTag.putInt("Type", this.type);
   }

   @Override
   public void generatePiece(
      WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos
   ) {
      if (this.type == 0) {
         this.buildDiamond(level, ((Block)CSBlocks.WINTEREIS.get()).defaultBlockState(), pos, box, 10, 0.4, false);
         UnmodifiableIterator var8 = this.get8WayPoses(4).iterator();

         while (var8.hasNext()) {
            Pair<Integer, Integer> corner = (Pair<Integer, Integer>)var8.next();
            this.buildDiamond(
               level,
               ((Block)CSBlocks.WINTEREIS.get()).defaultBlockState(),
               pos.offset((Integer)corner.getFirst(), 0, (Integer)corner.getSecond()),
               box,
               4,
               0.25,
               false
            );
         }

         var8 = this.getCornerPoses(20).iterator();

         while (var8.hasNext()) {
            Pair<Integer, Integer> corner = (Pair<Integer, Integer>)var8.next();
            this.buildDiamond(
               level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos.offset((Integer)corner.getFirst(), 16, (Integer)corner.getSecond()), box, 4, 0.3, true
            );
         }

         this.buildCircle(level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos, box, 20);
         this.buildCircle(level, Blocks.DARK_PRISMARINE.defaultBlockState(), pos.above(12), box, 14);
         this.buildCircle(level, Blocks.DARK_PRISMARINE.defaultBlockState(), pos.above(20), box, 8);
         this.buildCircle(level, Blocks.DARK_PRISMARINE.defaultBlockState(), pos.below(12), box, 14);
         this.buildCircle(level, Blocks.DARK_PRISMARINE.defaultBlockState(), pos.below(20), box, 8);
         this.constructBridgeSet(level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos, box, 16);
      }

      if (this.type == 1) {
         this.buildDiamond(level, Blocks.ICE.defaultBlockState(), pos, box, 8, 0.5, false);
         this.constructBridgeSet(level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos, box, 12);
      }

      if (this.type == 3) {
         this.buildDiamond(level, Blocks.ICE.defaultBlockState(), pos, box, 4, 0.5, false);
         this.constructBridgeSet(level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos, box, 8);
         UnmodifiableIterator var11 = this.getCornerPoses(12).iterator();

         while (var11.hasNext()) {
            Pair<Integer, Integer> corner = (Pair<Integer, Integer>)var11.next();
            this.buildDiamond(
               level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos.offset((Integer)corner.getFirst(), 0, (Integer)corner.getSecond()), box, 3, 0.3, true
            );
         }
      }

      if (this.type == 4) {
         this.buildDiamond(level, Blocks.ICE.defaultBlockState(), pos, box, 2, 0.5, false);
         this.constructBridgeSet(level, Blocks.PRISMARINE_BRICKS.defaultBlockState(), pos, box, 6);
      }
   }

   public void buildCircle(WorldGenLevel level, BlockState blockState, BlockPos pos, BoundingBox box, int radius) {
      for (int cr = 0; cr <= 360; cr++) {
         this.putBlock(level, blockState, pos.offset((int)(Math.sin(cr) * radius), 0, (int)(Math.cos(cr) * radius)), box);
      }
   }

   public void constructBridgeSet(WorldGenLevel level, BlockState blockState, BlockPos pos, BoundingBox box, int radius) {
      this.buildCircle(level, blockState, pos, box, radius);
      if (this.type == 0 || this.type == 1) {
         for (Direction direction : Plane.HORIZONTAL) {
            this.buildBridge(level, blockState, pos, box, radius, direction);
         }
      }

      if (this.type == 3 && Plane.HORIZONTAL.test(this.getOrientation())) {
         this.buildBridge(level, blockState, pos, box, radius, this.getOrientation());
         this.buildBridge(level, blockState, pos, box, radius, this.getOrientation().getClockWise());
      }

      if (this.type == 4 && Plane.HORIZONTAL.test(this.getOrientation())) {
         this.buildBridge(level, blockState, pos, box, radius, this.getOrientation());
      }
   }

   public void buildBridge(WorldGenLevel level, BlockState blockState, BlockPos pos, BoundingBox box, int radius, Direction direction) {
      switch (direction) {
         case NORTH:
            for (int sz = -radius; sz >= -24; sz--) {
               for (int sx = -2; sx <= 2; sx++) {
                  this.putBlock(level, blockState, pos.offset(sx, 0, sz), box);
               }
            }
            break;
         case EAST:
            for (int sx = radius; sx <= 24; sx++) {
               for (int sz = -2; sz <= 2; sz++) {
                  this.putBlock(level, blockState, pos.offset(sx, 0, sz), box);
               }
            }
            break;
         case SOUTH:
            for (int sz = radius; sz <= 24; sz++) {
               for (int sx = -2; sx <= 2; sx++) {
                  this.putBlock(level, blockState, pos.offset(sx, 0, sz), box);
               }
            }
            break;
         case WEST:
            for (int sx = -radius; sx >= -24; sx--) {
               for (int sz = -2; sz <= 2; sz++) {
                  this.putBlock(level, blockState, pos.offset(sx, 0, sz), box);
               }
            }
      }
   }

   public void buildDiamond(WorldGenLevel level, BlockState blockState, BlockPos pos, BoundingBox box, int radius, double heightMod, boolean generateBelow) {
      for (int sy = -64; sy <= 64; sy++) {
         for (int sx = -radius; sx <= radius; sx++) {
            for (int sz = -radius; sz <= radius; sz++) {
               if (Math.abs(sx) + Math.abs(sz) + Math.abs(sy * heightMod) <= radius && Math.pow(sx, 2.0) + Math.pow(sz, 2.0) <= radius) {
                  MutableBlockPos offset = pos.mutable().move(sx, sy, sz);
                  if (generateBelow) {
                     for (int ty = offset.getY(); ty > level.getMinBuildHeight(); ty--) {
                        this.putBlock(level, blockState, offset, box);
                        offset.move(Direction.DOWN);
                     }
                  } else {
                     this.putBlock(level, blockState, offset, box);
                  }
               }
            }
         }
      }
   }

   public ImmutableList<Pair<Integer, Integer>> get8WayPoses(int multiplier) {
      ArrayList<Pair<Integer, Integer>> list = new ArrayList(
         List.of(Pair.of(multiplier * 2, 0), Pair.of(0, -multiplier * 2), Pair.of(-multiplier * 2, 0), Pair.of(0, multiplier * 2))
      );
      list.addAll(this.getCornerPoses(multiplier));
      return ImmutableList.copyOf(list);
   }

   public ImmutableList<Pair<Integer, Integer>> getCornerPoses(int multiplier) {
      return ImmutableList.of(
         Pair.of(multiplier, multiplier), Pair.of(multiplier, -multiplier), Pair.of(-multiplier, multiplier), Pair.of(-multiplier, -multiplier)
      );
   }
}
