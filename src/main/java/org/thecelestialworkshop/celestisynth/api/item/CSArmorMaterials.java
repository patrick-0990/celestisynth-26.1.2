package org.thecelestialworkshop.celestisynth.api.item;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.equipment.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;

public class CSArmorMaterials {
   public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "celestisynth");
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SOLAR_CRYSTAL = ARMOR_MATERIALS.register(
      "solar_crystal",
      () -> new ArmorMaterial(
         (Map)Util.make(new EnumMap(Type.class), map -> {
            map.put(Type.BOOTS, 2);
            map.put(Type.LEGGINGS, 5);
            map.put(Type.CHESTPLATE, 7);
            map.put(Type.HELMET, 2);
            map.put(Type.BODY, 7);
         }),
         8,
         SoundEvents.ARMOR_EQUIP_GOLD,
         () -> Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.SOLAR_CRYSTAL.get()}),
         List.of(new Layer(Celestisynth.prefix("solar_crystal"))),
         1.0F,
         0.0F
      )
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LUNAR_STONE = ARMOR_MATERIALS.register(
      "lunar_stone",
      () -> new ArmorMaterial(
         (Map)Util.make(new EnumMap(Type.class), map -> {
            map.put(Type.BOOTS, 4);
            map.put(Type.LEGGINGS, 6);
            map.put(Type.CHESTPLATE, 7);
            map.put(Type.HELMET, 3);
            map.put(Type.BODY, 7);
         }),
         8,
         SoundEvents.ARMOR_EQUIP_GOLD,
         () -> Ingredient.of(new ItemLike[]{(ItemLike)CSBlocks.LUNAR_STONE.get()}),
         List.of(new Layer(Celestisynth.prefix("lunar_stone"))),
         1.5F,
         2.0F
      )
   );
   private static final EnumMap<Type, Integer> HEALTH_FUNCTION_FOR_TYPE = (EnumMap<Type, Integer>)Util.make(new EnumMap(Type.class), map -> {
      map.put(Type.BOOTS, 13);
      map.put(Type.LEGGINGS, 15);
      map.put(Type.CHESTPLATE, 16);
      map.put(Type.HELMET, 11);
      map.put(Type.BODY, 16);
   });

   public static int durability(Type type) {
      return (Integer)HEALTH_FUNCTION_FOR_TYPE.getOrDefault(type, 0);
   }

   public static boolean isMaterial(Holder<ArmorMaterial> material, DeferredHolder<ArmorMaterial, ArmorMaterial> other) {
      return material.value() == other.get();
   }
}
