package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.api.item.CSArmorItem;
import org.thecelestialworkshop.celestisynth.api.item.CSArmorMaterials;
import org.thecelestialworkshop.celestisynth.common.entity.helper.MonolithRunes;
import org.thecelestialworkshop.celestisynth.common.item.misc.CelestialCoreItem;
import org.thecelestialworkshop.celestisynth.common.item.misc.CelestialDebuggerItem;
import org.thecelestialworkshop.celestisynth.common.item.misc.StarMonolithItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.AquafloraItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.BreezebreakerItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.CrescentiaItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.FrostboundItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.KeresItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.PoltergeistItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;
import org.thecelestialworkshop.celestisynth.common.item.weapons.SolarisItem;

/**
 * Items. Since 1.21.2 the item id must be set on {@link Item.Properties} before construction, so every
 * item is registered through {@code registerItem}, which hands the factory properties that carry the id.
 */
public class CSItems {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("celestisynth");

   public static final DeferredItem<Item> CELESTIAL_CORE = ITEMS.registerItem(
      "celestial_core", props -> new CelestialCoreItem(props.rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> CELESTIAL_CORE_HEATED = ITEMS.registerItem(
      "celestial_core_heated", props -> new CelestialCoreItem(props.rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> SUPERNAL_NETHERITE_INGOT = ITEMS.registerItem(
      "supernal_netherite_ingot", props -> new Item(props.rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> CELESTIAL_NETHERITE_INGOT = ITEMS.registerItem(
      "celestial_netherite_ingot", props -> new Item(props.rarity(Rarity.RARE))
   );
   public static final DeferredItem<Item> LUNAR_SCRAP = ITEMS.registerItem("lunar_scrap", Item::new);
   public static final DeferredItem<Item> EYEBOMINATION = ITEMS.registerItem("eyebomination", Item::new);
   public static final DeferredItem<Item> STARSTRUCK_SCRAP = ITEMS.registerItem("starstruck_scrap", Item::new);
   public static final DeferredItem<Item> STARSTRUCK_FEATHER = ITEMS.registerItem("starstruck_feather", Item::new);
   public static final DeferredItem<Item> WINTEREIS_SHARD = ITEMS.registerItem("wintereis_shard", Item::new);
   public static final DeferredItem<Item> CRISMSON_PIECE = ITEMS.registerItem("crimson_piece", Item::new);
   public static final DeferredItem<Item> SOLAR_CRYSTAL_HELMET = armor("solar_crystal_helmet", CSArmorMaterials.SOLAR_CRYSTAL, ArmorType.HELMET);
   public static final DeferredItem<Item> SOLAR_CRYSTAL_CHESTPLATE = armor("solar_crystal_chestplate", CSArmorMaterials.SOLAR_CRYSTAL, ArmorType.CHESTPLATE);
   public static final DeferredItem<Item> SOLAR_CRYSTAL_LEGGINGS = armor("solar_crystal_leggings", CSArmorMaterials.SOLAR_CRYSTAL, ArmorType.LEGGINGS);
   public static final DeferredItem<Item> SOLAR_CRYSTAL_BOOTS = armor("solar_crystal_boots", CSArmorMaterials.SOLAR_CRYSTAL, ArmorType.BOOTS);
   public static final DeferredItem<Item> LUNAR_STONE_HELMET = armor("lunar_stone_helmet", CSArmorMaterials.LUNAR_STONE, ArmorType.HELMET);
   public static final DeferredItem<Item> LUNAR_STONE_CHESTPLATE = armor("lunar_stone_chestplate", CSArmorMaterials.LUNAR_STONE, ArmorType.CHESTPLATE);
   public static final DeferredItem<Item> LUNAR_STONE_LEGGINGS = armor("lunar_stone_leggings", CSArmorMaterials.LUNAR_STONE, ArmorType.LEGGINGS);
   public static final DeferredItem<Item> LUNAR_STONE_BOOTS = armor("lunar_stone_boots", CSArmorMaterials.LUNAR_STONE, ArmorType.BOOTS);
   public static final DeferredItem<Item> STAR_MONOLITH = ITEMS.registerItem(
      "star_monolith", props -> new StarMonolithItem(props, MonolithRunes.NO_RUNE)
   );
   public static final DeferredItem<Item> STAR_MONOLITH_BLOOD = ITEMS.registerItem(
      "star_monolith_blood", props -> new StarMonolithItem(props, MonolithRunes.BLOOD_RUNE)
   );
   public static final DeferredItem<Item> TRAVERSER_SPAWN_EGG = ITEMS.registerItem(
      "traverser_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(CSEntityTypes.TRAVERSER.get()))
   );
   public static final DeferredItem<Item> TEMPEST_SPAWN_EGG = ITEMS.registerItem(
      "tempest_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(CSEntityTypes.TEMPEST.get()))
   );
   public static final DeferredItem<Item> SOLARIS = ITEMS.registerItem(
      "solaris", props -> new SolarisItem(CSItemTiers.CELESTIAL, 3, -2.5F, celestial(props))
   );
   public static final DeferredItem<Item> CRESCENTIA = ITEMS.registerItem(
      "crescentia", props -> new CrescentiaItem(CSItemTiers.CELESTIAL, 4, -2.7F, celestial(props))
   );
   public static final DeferredItem<Item> BREEZEBREAKER = ITEMS.registerItem(
      "breezebreaker", props -> new BreezebreakerItem(CSItemTiers.CELESTIAL, 1, -2.0F, celestial(props))
   );
   public static final DeferredItem<Item> POLTERGEIST = ITEMS.registerItem(
      "poltergeist", props -> new PoltergeistItem(CSItemTiers.CELESTIAL, 6, -3.1F, celestial(props))
   );
   public static final DeferredItem<Item> AQUAFLORA = ITEMS.registerItem(
      "aquaflora", props -> new AquafloraItem(CSItemTiers.CELESTIAL, -2, -1.1F, celestial(props))
   );
   public static final DeferredItem<Item> RAINFALL_SERENITY = ITEMS.registerItem(
      "rainfall_serenity", props -> new RainfallSerenityItem(celestial(props).durability(1200))
   );
   public static final DeferredItem<Item> FROSTBOUND = ITEMS.registerItem(
      "frostbound", props -> new FrostboundItem(CSItemTiers.CELESTIAL, 5, -2.7F, celestial(props))
   );
   public static final DeferredItem<Item> KERES = ITEMS.registerItem(
      "keres", props -> new KeresItem(CSItemTiers.CELESTIAL, 6, -2.9F, celestial(props))
   );
   public static final DeferredItem<Item> CELESTIAL_DEBUGGER = ITEMS.registerItem(
      "celestial_debugger", props -> new CelestialDebuggerItem(props.rarity(Rarity.EPIC))
   );

   private static Item.Properties celestial(Item.Properties props) {
      return props.fireResistant().rarity(CSRarityTypes.celestial());
   }

   private static DeferredItem<Item> armor(String name, ArmorMaterial material, ArmorType type) {
      return ITEMS.registerItem(name, props -> new CSArmorItem(material, type, props.fireResistant().rarity(Rarity.RARE)));
   }
}
