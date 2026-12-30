package org.thecelestialworkshop.celestisynth.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.api.item.CSTickingItem;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
   @Inject(method = "inventoryTick", at = @At("HEAD"))
   private void celestisynth$inventoryTickBothSides(Level level, Entity owner, @Nullable EquipmentSlot slot, CallbackInfo ci) {
      ItemStack self = (ItemStack)(Object)this;
      if (self.getItem() instanceof CSTickingItem item) {
         item.csInventoryTick(self, level, owner, slot);
      }
   }
}
