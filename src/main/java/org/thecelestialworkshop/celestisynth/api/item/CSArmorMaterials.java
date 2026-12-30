package org.thecelestialworkshop.celestisynth.api.item;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags;

/**
 * Armor materials. Since 1.21.2 {@link ArmorMaterial} is a plain record instead of a registry entry:
 * durability lives in the material and textures come from the equipment asset
 * ({@code assets/celestisynth/equipment/<name>.json}).
 */
public class CSArmorMaterials {
   public static final ResourceKey<EquipmentAsset> SOLAR_CRYSTAL_ASSET = asset("solar_crystal");
   public static final ResourceKey<EquipmentAsset> LUNAR_STONE_ASSET = asset("lunar_stone");

   public static final ArmorMaterial SOLAR_CRYSTAL = new ArmorMaterial(
      25, defense(2, 5, 7, 2, 7), 8, SoundEvents.ARMOR_EQUIP_GOLD, 1.0F, 0.0F, CSTags.Items.REPAIRS_SOLAR_CRYSTAL_ARMOR, SOLAR_CRYSTAL_ASSET
   );
   public static final ArmorMaterial LUNAR_STONE = new ArmorMaterial(
      29, defense(4, 6, 7, 3, 7), 8, SoundEvents.ARMOR_EQUIP_GOLD, 1.5F, 2.0F, CSTags.Items.REPAIRS_LUNAR_STONE_ARMOR, LUNAR_STONE_ASSET
   );

   private static ResourceKey<EquipmentAsset> asset(String name) {
      return ResourceKey.create(EquipmentAssets.ROOT_ID, Celestisynth.prefix(name));
   }

   private static Map<ArmorType, Integer> defense(int boots, int leggings, int chestplate, int helmet, int body) {
      Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
      map.put(ArmorType.BOOTS, boots);
      map.put(ArmorType.LEGGINGS, leggings);
      map.put(ArmorType.CHESTPLATE, chestplate);
      map.put(ArmorType.HELMET, helmet);
      map.put(ArmorType.BODY, body);
      return map;
   }

   public static boolean isMaterial(ArmorMaterial material, ArmorMaterial other) {
      return material == other;
   }
}
