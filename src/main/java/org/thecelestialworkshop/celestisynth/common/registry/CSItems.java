package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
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

public class CSItems {
   public static final Items ITEMS = DeferredRegister.createItems("celestisynth");
   public static final DeferredItem<Item> CELESTIAL_CORE = ITEMS.register(
      "celestial_core", () -> new CelestialCoreItem(new Properties().rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> CELESTIAL_CORE_HEATED = ITEMS.register(
      "celestial_core_heated", () -> new CelestialCoreItem(new Properties().rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> SUPERNAL_NETHERITE_INGOT = ITEMS.register(
      "supernal_netherite_ingot", () -> new Item(new Properties().rarity(Rarity.UNCOMMON))
   );
   public static final DeferredItem<Item> CELESTIAL_NETHERITE_INGOT = ITEMS.register(
      "celestial_netherite_ingot", () -> new Item(new Properties().rarity(Rarity.RARE))
   );
   public static final DeferredItem<Item> LUNAR_SCRAP = ITEMS.register("lunar_scrap", () -> new Item(new Properties()));
   public static final DeferredItem<Item> EYEBOMINATION = ITEMS.register("eyebomination", () -> new Item(new Properties()));
   public static final DeferredItem<Item> STARSTRUCK_SCRAP = ITEMS.register("starstruck_scrap", () -> new Item(new Properties()));
   public static final DeferredItem<Item> STARSTRUCK_FEATHER = ITEMS.register("starstruck_feather", () -> new Item(new Properties()));
   public static final DeferredItem<Item> WINTEREIS_SHARD = ITEMS.register("wintereis_shard", () -> new Item(new Properties()));
   public static final DeferredItem<Item> CRISMSON_PIECE = ITEMS.register("crimson_piece", () -> new Item(new Properties()));
   public static final DeferredItem<Item> SOLAR_CRYSTAL_HELMET = ITEMS.register(
      "solar_crystal_helmet",
      () -> new CSArmorItem(
         CSArmorMaterials.SOLAR_CRYSTAL, Type.HELMET, new Properties().fireResistant().durability(Type.HELMET.getDurability(25)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> SOLAR_CRYSTAL_CHESTPLATE = ITEMS.register(
      "solar_crystal_chestplate",
      () -> new CSArmorItem(
         CSArmorMaterials.SOLAR_CRYSTAL, Type.CHESTPLATE, new Properties().fireResistant().durability(Type.CHESTPLATE.getDurability(25)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> SOLAR_CRYSTAL_LEGGINGS = ITEMS.register(
      "solar_crystal_leggings",
      () -> new CSArmorItem(
         CSArmorMaterials.SOLAR_CRYSTAL, Type.LEGGINGS, new Properties().fireResistant().durability(Type.LEGGINGS.getDurability(25)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> SOLAR_CRYSTAL_BOOTS = ITEMS.register(
      "solar_crystal_boots",
      () -> new CSArmorItem(
         CSArmorMaterials.SOLAR_CRYSTAL, Type.BOOTS, new Properties().fireResistant().durability(Type.BOOTS.getDurability(25)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> LUNAR_STONE_HELMET = ITEMS.register(
      "lunar_stone_helmet",
      () -> new CSArmorItem(
         CSArmorMaterials.LUNAR_STONE, Type.HELMET, new Properties().fireResistant().durability(Type.HELMET.getDurability(29)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> LUNAR_STONE_CHESTPLATE = ITEMS.register(
      "lunar_stone_chestplate",
      () -> new CSArmorItem(
         CSArmorMaterials.LUNAR_STONE, Type.CHESTPLATE, new Properties().fireResistant().durability(Type.CHESTPLATE.getDurability(29)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> LUNAR_STONE_LEGGINGS = ITEMS.register(
      "lunar_stone_leggings",
      () -> new CSArmorItem(
         CSArmorMaterials.LUNAR_STONE, Type.LEGGINGS, new Properties().fireResistant().durability(Type.LEGGINGS.getDurability(29)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> LUNAR_STONE_BOOTS = ITEMS.register(
      "lunar_stone_boots",
      () -> new CSArmorItem(
         CSArmorMaterials.LUNAR_STONE, Type.BOOTS, new Properties().fireResistant().durability(Type.BOOTS.getDurability(29)).rarity(Rarity.RARE)
      )
   );
   public static final DeferredItem<Item> STAR_MONOLITH = ITEMS.register("star_monolith", () -> new StarMonolithItem(new Properties(), MonolithRunes.NO_RUNE));
   public static final DeferredItem<Item> STAR_MONOLITH_BLOOD = ITEMS.register(
      "star_monolith_blood", () -> new StarMonolithItem(new Properties(), MonolithRunes.BLOOD_RUNE)
   );
   public static final DeferredItem<Item> TRAVERSER_SPAWN_EGG = ITEMS.register(
      "traverser_spawn_egg", () -> new DeferredSpawnEggItem(CSEntityTypes.TRAVERSER, 917528, 16711680, new Properties())
   );
   public static final DeferredItem<Item> TEMPEST_SPAWN_EGG = ITEMS.register(
      "tempest_spawn_egg", () -> new DeferredSpawnEggItem(CSEntityTypes.TEMPEST, 0, 0, new Properties())
   );
   public static final DeferredItem<Item> SOLARIS = ITEMS.register(
      "solaris", () -> new SolarisItem(CSItemTiers.CELESTIAL, 3, -2.5F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> CRESCENTIA = ITEMS.register(
      "crescentia", () -> new CrescentiaItem(CSItemTiers.CELESTIAL, 4, -2.7F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> BREEZEBREAKER = ITEMS.register(
      "breezebreaker", () -> new BreezebreakerItem(CSItemTiers.CELESTIAL, 1, -2.0F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> POLTERGEIST = ITEMS.register(
      "poltergeist", () -> new PoltergeistItem(CSItemTiers.CELESTIAL, 6, -3.1F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> AQUAFLORA = ITEMS.register(
      "aquaflora", () -> new AquafloraItem(CSItemTiers.CELESTIAL, -2, -1.1F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> RAINFALL_SERENITY = ITEMS.register(
      "rainfall_serenity", () -> new RainfallSerenityItem(new Properties().fireResistant().durability(1200).rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> FROSTBOUND = ITEMS.register(
      "frostbound", () -> new FrostboundItem(CSItemTiers.CELESTIAL, 5, -2.7F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> KERES = ITEMS.register(
      "keres", () -> new KeresItem(CSItemTiers.CELESTIAL, 6, -2.9F, new Properties().fireResistant().rarity(CSRarityTypes.celestial()))
   );
   public static final DeferredItem<Item> CELESTIAL_DEBUGGER = ITEMS.register(
      "celestial_debugger", () -> new CelestialDebuggerItem(new Properties().rarity(Rarity.EPIC))
   );
}
