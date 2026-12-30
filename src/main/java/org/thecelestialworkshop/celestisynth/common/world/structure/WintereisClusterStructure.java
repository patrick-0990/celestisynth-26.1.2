package org.thecelestialworkshop.celestisynth.common.world.structure;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.common.registry.CSStructures;

public class WintereisClusterStructure extends Structure {
   public static final MapCodec<WintereisClusterStructure> CODEC = simpleCodec(WintereisClusterStructure::new);

   public WintereisClusterStructure(StructureSettings settings) {
      super(settings);
   }

   @NotNull
   public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      return onTopOfChunkCenter(context, Types.WORLD_SURFACE_WG, builder -> this.generatePieces(builder, context));
   }

   private void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
      BlockPos placePos = context.chunkPos().getMiddleBlockPosition(70);
      builder.addPiece(new WintereisClusterPiece(context.random(), placePos, Direction.NORTH, 0));

      for (Direction direction : Plane.HORIZONTAL) {
         builder.addPiece(new WintereisClusterPiece(context.random(), placePos.relative(direction, 48), direction, 1));
         builder.addPiece(new WintereisClusterPiece(context.random(), placePos.relative(direction, 96), direction.getOpposite(), 4));
      }

      builder.addPiece(new WintereisClusterPiece(context.random(), placePos.offset(48, 0, -48), Direction.SOUTH, 3));
      builder.addPiece(new WintereisClusterPiece(context.random(), placePos.offset(48, 0, 48), Direction.WEST, 3));
      builder.addPiece(new WintereisClusterPiece(context.random(), placePos.offset(-48, 0, 48), Direction.NORTH, 3));
      builder.addPiece(new WintereisClusterPiece(context.random(), placePos.offset(-48, 0, -48), Direction.EAST, 3));
   }

   @NotNull
   public StructureType<?> type() {
      return (StructureType<?>)CSStructures.WINTEREIS_CLUSTER_TYPE.get();
   }
}
