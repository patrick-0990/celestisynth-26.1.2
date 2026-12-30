package org.thecelestialworkshop.celestisynth.common.compat.spellbooks;

import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ISSCompatItems {
   public static final DeferredRegister<Item> SPELLBOOKS_ITEMS = DeferredRegister.create(Registries.ITEM, "celestisynth");
   public static final DeferredHolder<Item, Item> CELESTIAL_SPELLBOOK = SPELLBOOKS_ITEMS.register(
      "celestial_spell_book", () -> ISSItemUtil.applyCelestialSpellbookAttributes(new SpellBook(14, new Properties().rarity(Rarity.EPIC)))
   );
}
