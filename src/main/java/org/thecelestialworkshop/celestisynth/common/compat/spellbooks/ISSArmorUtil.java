package org.thecelestialworkshop.celestisynth.common.compat.spellbooks;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSArmorMaterials;

public class ISSArmorUtil {
   public static void addSpellbookAttributesOnArmor(Builder map, EquipmentSlotGroup group, Holder<ArmorMaterial> armorMaterial) {
      if (CSArmorMaterials.isMaterial(armorMaterial, CSArmorMaterials.SOLAR_CRYSTAL)) {
         map.add(AttributeRegistry.MAX_MANA, new AttributeModifier(Celestisynth.prefix("armor_max_mana"), 10.0, Operation.ADD_VALUE), group);
         map.add(
            AttributeRegistry.FIRE_MAGIC_RESIST,
            new AttributeModifier(Celestisynth.prefix("armor_fire_magic_resist"), 0.1, Operation.ADD_MULTIPLIED_BASE),
            group
         );
      }

      if (CSArmorMaterials.isMaterial(armorMaterial, CSArmorMaterials.LUNAR_STONE)) {
         map.add(AttributeRegistry.MAX_MANA, new AttributeModifier(Celestisynth.prefix("armor_max_mana"), 10.0, Operation.ADD_VALUE), group);
         map.add(AttributeRegistry.SPELL_RESIST, new AttributeModifier(Celestisynth.prefix("armor_spell_resist"), 0.05, Operation.ADD_MULTIPLIED_BASE), group);
      }
   }
}
