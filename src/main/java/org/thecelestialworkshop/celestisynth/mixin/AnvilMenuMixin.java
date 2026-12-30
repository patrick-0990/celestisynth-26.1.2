package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
   @Inject(method = "createResult", at = @At("RETURN"))
   private void keepLunarArmorName(CallbackInfo ci) {
      AnvilMenu menu = (AnvilMenu)(Object)this;
      ItemStack armor = menu.getSlot(0).getItem();
      if (armor.is((Item)CSItems.LUNAR_STONE_LEGGINGS.get()) || armor.is((Item)CSItems.LUNAR_STONE_BOOTS.get())) {
         ItemStack book = menu.getSlot(1).getItem();
         ItemStack result = menu.getSlot(2).getItem();
         if (book.is(Items.ENCHANTED_BOOK) && !result.isEmpty() && !armor.has(DataComponents.CUSTOM_NAME)) {
            Component name = (Component)result.get(DataComponents.CUSTOM_NAME);
            if (name != null && name.getString().equals(book.getHoverName().getString())) {
               result.remove(DataComponents.CUSTOM_NAME);
            }
         }
      }
   }
}
