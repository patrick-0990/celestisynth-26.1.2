package org.thecelestialworkshop.celestisynth.common.registry;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;

public class CSCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "celestisynth");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CELESTISYNTH = CREATIVE_MODE_TABS.register(
      "celestisynth_tab",
      () -> CreativeModeTab.builder()
         .icon(() -> new ItemStack((ItemLike)CSItems.FROSTBOUND.get()))
         .title(Component.translatable("creativetab.celestisynth_tab"))
         .displayItems((pParameters, pOutput) -> {
            acceptItemRegistry(pOutput, CSItems.ITEMS.getEntries());
            acceptBlockRegistry(pOutput, CSBlocks.BLOCKS.getEntries());
            acceptEnchantments(pOutput, pParameters.holders());
                  // TODO(integration): Iron's Spells spellbook items (ISSCompatItems).
         })
         .build()
   );

   public static void acceptItemRegistry(Output output, Collection<DeferredHolder<Item, ? extends Item>> registry) {
      for (DeferredHolder<Item, ? extends Item> item : registry) {
         if (!getBlackList().contains(item)) {
            output.accept((ItemLike)item.get());
         }
      }
   }

   /** Adds blocks whose item is not already in CSItems.ITEMS: block items are registered there, and a tab rejects duplicates. */
   public static void acceptBlockRegistry(Output output, Collection<DeferredHolder<Block, ? extends Block>> registry) {
      java.util.Set<Item> itemsInTab = new java.util.HashSet<>();
      CSItems.ITEMS.getEntries().forEach(item -> itemsInTab.add(item.get()));
      for (DeferredHolder<Block, ? extends Block> block : registry) {
         Item blockItem = block.get().asItem();
         if (!getBlackList().contains(block) && blockItem != net.minecraft.world.item.Items.AIR && !itemsInTab.contains(blockItem)) {
            output.accept((ItemLike)block.get());
         }
      }
   }

   public static void acceptEnchantments(Output output, Provider lookup) {
      RegistryLookup<Enchantment> enchantments = lookup.lookupOrThrow(Registries.ENCHANTMENT);

      for (Reference<Enchantment> enchantment : enchantments.listElements().toList()) {
         if (enchantment.key().identifier().getNamespace().equals("celestisynth")) {
            for (int i = ((Enchantment)enchantment.value()).getMinLevel(); i <= ((Enchantment)enchantment.value()).getMaxLevel(); i++) {
               output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, i)));
            }
         }
      }
   }

   public static List<DeferredHolder<?, ? extends ItemLike>> getBlackList() {
      return List.of(CSItems.TEMPEST_SPAWN_EGG, CSItems.CELESTIAL_DEBUGGER);
   }
}
