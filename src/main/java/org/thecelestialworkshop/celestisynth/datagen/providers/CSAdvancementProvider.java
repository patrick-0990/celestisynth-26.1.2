package org.thecelestialworkshop.celestisynth.datagen.providers;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

public class CSAdvancementProvider extends AdvancementProvider {
   public CSAdvancementProvider(PackOutput output, CompletableFuture<Provider> registries, ExistingFileHelper existingFileHelper) {
      super(output, registries, existingFileHelper, List.of(new CSAdvancementProvider.CSItemAdvancements()));
   }

   public static class CSItemAdvancements implements AdvancementGenerator {
      public void generate(Provider registries, Consumer<AdvancementHolder> consumer, ExistingFileHelper existingFileHelper) {
         AdvancementHolder rootObtainedCore = Builder.advancement()
            .display(
               (ItemLike)CSItems.CELESTIAL_CORE.get(),
               Component.translatable("advancement.celestisynth.obtain_celestial_core.title"),
               Component.translatable("advancement.celestisynth.obtain_celestial_core.description"),
               Celestisynth.prefix("textures/block/zephyr_deposit.png"),
               AdvancementType.TASK,
               false,
               true,
               false
            )
            .addCriterion("obtained_core", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE.get()}))
            .save(consumer, Celestisynth.prefix("root"), existingFileHelper);
         AdvancementHolder getSupernalIngot = this.obtainItem(
            consumer, existingFileHelper, rootObtainedCore, CSItems.SUPERNAL_NETHERITE_INGOT, AdvancementType.TASK, false
         );
         AdvancementHolder obtainedCelestialIngot = this.obtainItem(
            consumer, existingFileHelper, getSupernalIngot, CSItems.CELESTIAL_NETHERITE_INGOT, AdvancementType.TASK, false
         );
         AdvancementHolder placeCelestialTable = this.createAdvancement(
            consumer,
            existingFileHelper,
            obtainedCelestialIngot,
            "place_celestial_table",
            AdvancementType.CHALLENGE,
            true,
            CSBlocks.CELESTIAL_CRAFTING_TABLE,
            net.minecraft.advancements.critereon.EnterBlockTrigger.TriggerInstance::entersBlock
         );
         CSItems.ITEMS
            .getEntries()
            .stream()
            .filter(weapon -> weapon.get() instanceof CSWeapon)
            .forEach(item -> this.obtainItem(consumer, existingFileHelper, placeCelestialTable, item, AdvancementType.GOAL, false));
      }

      private AdvancementHolder obtainItem(
         Consumer<AdvancementHolder> dataSaver,
         ExistingFileHelper existingFileHelper,
         AdvancementHolder parent,
         DeferredHolder<Item, ? extends Item> require,
         AdvancementType frameType,
         boolean toChat
      ) {
         return this.createAdvancement(
            dataSaver,
            existingFileHelper,
            parent,
            "obtain_" + require.getId().getPath(),
            frameType,
            toChat,
            require,
            xva$0 -> TriggerInstance.hasItems(new ItemLike[]{xva$0})
         );
      }

      private <ToCheck extends ItemLike> AdvancementHolder createAdvancement(
         Consumer<AdvancementHolder> consumer,
         ExistingFileHelper existingFileHelper,
         AdvancementHolder parent,
         String saveName,
         AdvancementType frame,
         boolean toChat,
         DeferredHolder<? super ToCheck, ToCheck> toCheck,
         Function<ToCheck, Criterion<?>> triggerFactory
      ) {
         return this.createAdvancement(
            consumer, existingFileHelper, parent, saveName, (ItemLike)toCheck.get(), frame, toChat, (ItemLike)toCheck.get(), triggerFactory
         );
      }

      private <ToCheck> AdvancementHolder createAdvancement(
         Consumer<AdvancementHolder> consumer,
         ExistingFileHelper existingFileHelper,
         AdvancementHolder parent,
         String saveName,
         ItemLike displayIcon,
         AdvancementType frame,
         boolean toChat,
         ToCheck toCheck,
         Function<ToCheck, Criterion<?>> triggerFactory
      ) {
         ResourceLocation fileName = Celestisynth.prefix(saveName);
         String languageKey = fileName.toLanguageKey("advancement");
         return Builder.advancement()
            .parent(parent)
            .display(
               displayIcon,
               Component.translatable(languageKey + ".title"),
               Component.translatable(languageKey + ".description"),
               null,
               frame,
               true,
               toChat,
               false
            )
            .addCriterion("criteria", (Criterion)triggerFactory.apply(toCheck))
            .save(consumer, fileName, existingFileHelper);
      }
   }
}
