package org.thecelestialworkshop.celestisynth.common.compat.spellbooks;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.item.weapons.AquafloraItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.BreezebreakerItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.CrescentiaItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.FrostboundItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.KeresItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.PoltergeistItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.SolarisItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSAttributes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.datagen.providers.CSRecipeProvider;

public class ISSItemUtil {
   public static SpellBook applyCelestialSpellbookAttributes(SpellBook book) {
      return book.withAttribute(CSAttributes.CELESTIAL_DAMAGE, 0.1)
         .withAttribute(AttributeRegistry.COOLDOWN_REDUCTION, 0.1)
         .withAttribute(AttributeRegistry.MANA_REGEN, 0.1);
   }

   public static void manageCompatAttributes(ItemAttributeModifierEvent event) {
      EquipmentSlotGroup hand = EquipmentSlotGroup.MAINHAND;
      if (event.getItemStack().getItem() instanceof SolarisItem) {
         event.addModifier(AttributeRegistry.FIRE_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("sol_fir"), 0.1, Operation.ADD_MULTIPLIED_BASE), hand);
         event.addModifier(
            AttributeRegistry.FIRE_MAGIC_RESIST, new AttributeModifier(Celestisynth.prefix("sol_fir_def"), 0.2, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }

      if (event.getItemStack().getItem() instanceof CrescentiaItem) {
         event.addModifier(AttributeRegistry.SPELL_RESIST, new AttributeModifier(Celestisynth.prefix("cre_def"), 0.25, Operation.ADD_MULTIPLIED_BASE), hand);
      }

      if (event.getItemStack().getItem() instanceof BreezebreakerItem) {
         event.addModifier(
            AttributeRegistry.NATURE_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("bre_nat"), 0.25, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }

      if (event.getItemStack().getItem() instanceof PoltergeistItem) {
         event.addModifier(
            AttributeRegistry.ENDER_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("pol_end"), 0.15, Operation.ADD_MULTIPLIED_BASE), hand
         );
         event.addModifier(
            AttributeRegistry.ENDER_MAGIC_RESIST, new AttributeModifier(Celestisynth.prefix("pol_end_def"), 0.15, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }

      if (event.getItemStack().getItem() instanceof AquafloraItem) {
         event.addModifier(
            AttributeRegistry.NATURE_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("aqu_nat"), 0.1, Operation.ADD_MULTIPLIED_BASE), hand
         );
         event.addModifier(
            AttributeRegistry.NATURE_MAGIC_RESIST, new AttributeModifier(Celestisynth.prefix("aqu_nat_def"), 0.2, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }

      if (event.getItemStack().getItem() instanceof RainfallSerenityItem) {
         event.addModifier(AttributeRegistry.SPELL_POWER, new AttributeModifier(Celestisynth.prefix("rai_pow"), 0.075, Operation.ADD_MULTIPLIED_BASE), hand);
         event.addModifier(AttributeRegistry.MANA_REGEN, new AttributeModifier(Celestisynth.prefix("rai_mana_reg"), 0.1, Operation.ADD_MULTIPLIED_BASE), hand);
      }

      if (event.getItemStack().getItem() instanceof FrostboundItem) {
         event.addModifier(AttributeRegistry.ICE_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("fro_ice"), 0.2, Operation.ADD_MULTIPLIED_BASE), hand);
         event.addModifier(
            AttributeRegistry.ICE_MAGIC_RESIST, new AttributeModifier(Celestisynth.prefix("fro_ice_def"), 0.2, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }

      if (event.getItemStack().getItem() instanceof KeresItem) {
         event.addModifier(AttributeRegistry.BLOOD_SPELL_POWER, new AttributeModifier(Celestisynth.prefix("ker_blo"), 0.1, Operation.ADD_MULTIPLIED_BASE), hand);
         event.addModifier(
            AttributeRegistry.BLOOD_MAGIC_RESIST, new AttributeModifier(Celestisynth.prefix("ker_blo_def"), 0.2, Operation.ADD_MULTIPLIED_BASE), hand
         );
      }
   }

   public static void manageRecipeCompatibility(RecipeOutput output, CSRecipeProvider provider) {
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ISSCompatItems.CELESTIAL_SPELLBOOK.get())
         .pattern("xcx")
         .pattern("xbp")
         .pattern("xcx")
         .define('x', Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()}))
         .define('c', Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE_HEATED.get()}))
         .define('b', Ingredient.of(new ItemLike[]{(ItemLike)ItemRegistry.RUINED_BOOK.get()}))
         .define('p', Ingredient.of(new ItemLike[]{Items.PAPER}))
         .unlockedBy("has_item", provider.hasItem((ItemLike)CSItems.CELESTIAL_NETHERITE_INGOT.get()))
         .save(output, provider.modLoc("celestial_spellbook"));
   }
}
