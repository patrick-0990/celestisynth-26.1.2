package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.SimpleTier;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.Blocks;

public class CSItemTiers {
   public static final Tier CELESTIAL = new SimpleTier(
      Blocks.INCORRECT_FOR_CELESTIAL_TOOL, 2550, 9.0F, 4.0F, 15, () -> Ingredient.of(new ItemLike[]{(ItemLike)CSItems.CELESTIAL_CORE_HEATED.get()})
   );
}
