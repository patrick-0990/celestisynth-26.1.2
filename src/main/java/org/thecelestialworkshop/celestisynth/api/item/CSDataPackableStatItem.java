package org.thecelestialworkshop.celestisynth.api.item;

import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.util.Lazy;

public interface CSDataPackableStatItem {
   IntSupplier getActualAttackDamage();

   DoubleSupplier getAttackSpeed();

   DoubleSupplier getAttackKnockback();

   DoubleSupplier getAttackReach();

   DoubleSupplier getBlockReach();

   Lazy<ItemAttributeModifiers> getAttributes();

   void setAttributes(Lazy<ItemAttributeModifiers> var1);
}
