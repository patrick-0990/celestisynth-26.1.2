package org.thecelestialworkshop.celestisynth.datagen.providers;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.renderer.internal.GeckolibItemSpecialRenderer;
import java.util.Set;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

/**
 * Blockstates, simple block and item models, and the item model definitions (assets/celestisynth/items) that items
 * need since 1.21.4. Replaces the old CSBlockstateProvider, CSItemModelProvider and BlockDatagenHelper.
 *
 * <p>Hand-made Blockbench models (weapons, Starlit Factory, Celestial Crafting Table) stay in src/main/resources and
 * are only referenced here. Block render layers come from texture transparency since 26.1, so the old render_type
 * entries are gone.
 */
public class CSModelProvider extends ModelProvider {
   /** Items drawn with the handheld (tool) transforms; everything else that is flat uses item/generated. */
   private static final Set<String> HANDHELD = Set.of("celestial_debugger");

   public CSModelProvider(PackOutput output) {
      super(output, Celestisynth.MODID);
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   @Override
   protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
      blockModels.createTrivialCube(CSBlocks.LUNAR_STONE.get());
      blockModels.createTrivialCube(CSBlocks.ZEPHYR_DEPOSIT.get());
      blockModels.createTrivialCube(CSBlocks.WINTEREIS.get());
      // A cross model turned to the facing, like amethyst clusters.
      blockModels.createAmethystCluster(CSBlocks.SOLAR_CRYSTAL.get());
      itemModels.generateFlatItem(CSBlocks.SOLAR_CRYSTAL.get().asItem(), ModelTemplates.FLAT_ITEM);
      // GeckoLib block entities: the blockstate points at the hand-made model, which holds the particle texture.
      this.handMadeBlock(blockModels, CSBlocks.CELESTIAL_CRAFTING_TABLE.get());
      this.handMadeBlock(blockModels, CSBlocks.STARLIT_FACTORY.get());

      for (var entry : CSItems.ITEMS.getEntries()) {
         Item item = entry.get();
         String name = entry.getId().getPath();
         if (item instanceof GeoAnimatable) {
            // GeckoLib draws the item; the base model (hand-made) only gives the display transforms.
            itemModels.itemModelOutput.accept(item, ItemModelUtils.specialModel(this.baseModel(item), new GeckolibItemSpecialRenderer.Unbaked()));
         } else if (item instanceof BlockItem) {
            // Simple block items default to their block model; Solar Crystal was given a flat model above.
            continue;
         } else {
            itemModels.generateFlatItem(item, HANDHELD.contains(name) ? ModelTemplates.FLAT_HANDHELD_ITEM : ModelTemplates.FLAT_ITEM);
         }
      }
   }

   private void handMadeBlock(BlockModelGenerators blockModels, Block block) {
      blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block))));
   }

   /** item/<name> for weapons; block items (the Starlit Factory) use their block model. */
   private net.minecraft.resources.Identifier baseModel(Item item) {
      return item instanceof BlockItem blockItem ? ModelLocationUtils.getModelLocation(blockItem.getBlock()) : ModelLocationUtils.getModelLocation(item);
   }
}
