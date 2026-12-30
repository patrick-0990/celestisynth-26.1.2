package org.thecelestialworkshop.celestisynth.datagen.providers;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.datagen.helpers.BlockDatagenHelper;

public class CSBlockstateProvider extends BlockStateProvider {
   private final BlockDatagenHelper helper = new BlockDatagenHelper(this.models(), this);

   public CSBlockstateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
      super(output, "celestisynth", exFileHelper);
   }

   protected void registerStatesAndModels() {
      this.helper.crossRotatable((Block)CSBlocks.SOLAR_CRYSTAL.get(), BlockDatagenHelper.RENDER_TYPE_CUTOUT);
      this.helper.cubeAll((Block)CSBlocks.LUNAR_STONE.get());
      this.helper.cubeAll((Block)CSBlocks.ZEPHYR_DEPOSIT.get());
      this.helper.cubeAll((Block)CSBlocks.WINTEREIS.get(), BlockDatagenHelper.RENDER_TYPE_TRANSLUCENT);
   }
}
