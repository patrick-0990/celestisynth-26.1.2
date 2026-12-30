package org.thecelestialworkshop.celestisynth.common.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record StarlitFactoryInput(Container container) implements RecipeInput {
   public ItemStack getItem(int index) {
      return this.container.getItem(index);
   }

   public int size() {
      return this.container.getContainerSize();
   }
}
