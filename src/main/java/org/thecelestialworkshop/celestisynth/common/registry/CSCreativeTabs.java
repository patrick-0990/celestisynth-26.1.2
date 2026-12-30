package org.thecelestialworkshop.celestisynth.common.registry;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.common.compat.spellbooks.ISSCompatItems;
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
            if (CSIntegrationManager.checkIronsSpellbooks()) {
               acceptItemRegistry(pOutput, ISSCompatItems.SPELLBOOKS_ITEMS.getEntries());
            }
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

   public static void acceptBlockRegistry(Output output, Collection<DeferredHolder<Block, ? extends Block>> registry) {
      for (DeferredHolder<Block, ? extends Block> block : registry) {
         if (!getBlackList().contains(block)) {
            output.accept((ItemLike)block.get());
         }
      }
   }

   public static void acceptEnchantments(Output output, Provider lookup) {
      RegistryLookup<Enchantment> enchantments = lookup.lookupOrThrow(Registries.ENCHANTMENT);

      for (Reference<Enchantment> enchantment : enchantments.listElements().toList()) {
         if (enchantment.key().location().getNamespace().equals("celestisynth")) {
            for (int i = ((Enchantment)enchantment.value()).getMinLevel(); i <= ((Enchantment)enchantment.value()).getMaxLevel(); i++) {
               output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, i)));
            }
         }
      }
   }

   public static List<DeferredHolder<?, ? extends ItemLike>> getBlackList() {
      return List.of(CSItems.TEMPEST_SPAWN_EGG, CSItems.CELESTIAL_DEBUGGER);
   }
}
