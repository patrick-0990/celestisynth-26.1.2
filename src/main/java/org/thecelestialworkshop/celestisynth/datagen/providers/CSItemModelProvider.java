package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

public class CSItemModelProvider extends ItemModelProvider {
   private static final List<DeferredItem<Item>> exemptions = new ArrayList();

   public CSItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      super(output, "celestisynth", existingFileHelper);
   }

   protected void registerModels() {
      exemptions.add(CSItems.SOLARIS);
      exemptions.add(CSItems.CRESCENTIA);
      exemptions.add(CSItems.BREEZEBREAKER);
      exemptions.add(CSItems.POLTERGEIST);
      exemptions.add(CSItems.AQUAFLORA);
      exemptions.add(CSItems.RAINFALL_SERENITY);
      exemptions.add(CSItems.FROSTBOUND);
      exemptions.add(CSItems.TRAVERSER_SPAWN_EGG);
      exemptions.add(CSItems.TEMPEST_SPAWN_EGG);
      this.defaultItem(CSItems.ITEMS.getEntries());
      this.defaultItem(CSItems.SOLAR_CRYSTAL_HELMET);
      this.defaultItem(CSItems.SOLAR_CRYSTAL_CHESTPLATE);
      this.defaultItem(CSItems.SOLAR_CRYSTAL_LEGGINGS);
      this.defaultItem(CSItems.SOLAR_CRYSTAL_BOOTS);
      this.defaultItem(CSItems.LUNAR_STONE_HELMET);
      this.defaultItem(CSItems.LUNAR_STONE_CHESTPLATE);
      this.defaultItem(CSItems.LUNAR_STONE_LEGGINGS);
      this.defaultItem(CSItems.LUNAR_STONE_BOOTS);
      this.spawnEgg(CSItems.TRAVERSER_SPAWN_EGG);
      this.csCustomModel(((Block)CSBlocks.SOLAR_CRYSTAL.get()).asItem(), this.getMcLoc("item/generated"));
      this.block(CSBlocks.LUNAR_STONE);
      this.block(CSBlocks.ZEPHYR_DEPOSIT);
      this.block(CSBlocks.WINTEREIS);
      this.csCustomModel((Item)CSItems.CELESTIAL_DEBUGGER.get(), this.getMcLoc("item/handheld"));
   }

   public void defaultItem(Collection<DeferredHolder<Item, ? extends Item>> items) {
      for (DeferredHolder<Item, ? extends Item> item : items) {
         if (exemptions.contains(item)) {
            return;
         }

         String name = item.getId().getPath();
         Item getItem = (Item)item.get();
         ResourceLocation datagenLoc = Celestisynth.prefix("item/" + name);
         ExistingModelFile modelType = !(getItem instanceof DiggerItem) && !(getItem instanceof SwordItem)
            ? this.getMcLoc("item/generated")
            : this.getMcLoc("item/handheld");
         if (getItem instanceof BlockItem) {
            return;
         }

         if (this.existingFileHelper.exists(datagenLoc, TEXTURE) || !this.existingFileHelper.exists(datagenLoc, MODEL)) {
            ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(name)).parent(modelType)).texture("layer0", "item/" + name);
         }
      }
   }

   public void defaultItem(DeferredItem<Item> item) {
      String name = item.getId().getPath();
      Item getItem = (Item)item.get();
      ExistingModelFile modelType = !(getItem instanceof DiggerItem) && !(getItem instanceof SwordItem)
         ? this.getMcLoc("item/generated")
         : this.getMcLoc("item/handheld");
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(name)).parent(modelType)).texture("layer0", "item/" + name);
   }

   public void spawnEgg(DeferredItem<Item> item) {
      String name = item.getId().getPath();
      Item getItem = (Item)item.get();
      ((ItemModelBuilder)this.getBuilder(name)).parent(this.getMcLoc("item/template_spawn_egg"));
   }

   public void block(DeferredBlock<Block> blockItem) {
      String name = blockItem.getId().getPath();
      ((ItemModelBuilder)this.getBuilder(name)).parent(this.getCSLoc("block/" + name));
   }

   public void csCustomModel(DeferredItem<Item> item, ExistingModelFile modelPath) {
      this.csCustomModel((Item)item.get(), modelPath);
   }

   public void csCustomModel(Item item, ExistingModelFile modelType) {
      String name = BuiltInRegistries.ITEM.getKey(item).getPath();
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(name)).parent(modelType)).texture("layer0", "item/" + name);
   }

   public void csSinglePredicatedModel(DeferredItem<Item> item, String modelPath, ResourceLocation predicate, String predicatedModelPath) {
      String name = item.getId().getPath();
      ExistingModelFile modelType = this.getCSLoc(modelPath);
      ExistingModelFile predModelType = this.getCSLoc(predicatedModelPath);
      ((ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(name)).parent(modelType)).texture("layer0", "item/" + name))
         .override()
         .predicate(predicate, 1.0F)
         .model(this.getBuilder(name + "_" + predicate.getPath()));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(name + "_" + predicate.getPath())).parent(predModelType))
         .texture("layer0", "item/" + name + "_" + predicate.getPath());
   }

   public ExistingModelFile getMcLoc(String mcModel) {
      return this.getExistingFile(this.mcLoc(mcModel));
   }

   public ExistingModelFile getCSLoc(String csModel) {
      return this.getExistingFile(this.csLoc(csModel));
   }

   public ResourceLocation csLoc(String name) {
      return Celestisynth.prefix(name);
   }
}
