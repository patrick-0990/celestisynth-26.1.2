package org.thecelestialworkshop.celestisynth.api.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Inventory tick that runs on both logical sides.
 *
 * <p>Since 1.21.5 {@code Item#inventoryTick} only runs on the server, but the weapons drive their
 * abilities (and client-only effects such as screen shake and UI pulses) from this tick on each side,
 * like they did in 1.21.1. {@code ItemStackMixin} calls this before the vanilla tick.
 *
 * @param slot {@link EquipmentSlot#MAINHAND} for the selected hotbar slot, {@link EquipmentSlot#OFFHAND}
 *             or an armor slot for equipment, {@code null} for any other inventory slot
 */
public interface CSTickingItem {
   void csInventoryTick(ItemStack stack, Level level, Entity owner, @Nullable EquipmentSlot slot);
}
