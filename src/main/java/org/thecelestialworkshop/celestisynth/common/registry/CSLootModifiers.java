package org.thecelestialworkshop.celestisynth.common.registry;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import org.thecelestialworkshop.celestisynth.datagen.helpers.MergeLootTablesModifier;

public class CSLootModifiers {
   public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(
      Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "celestisynth"
   );
   public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<MergeLootTablesModifier>> MERGE_TABLES = LOOT_MODIFIERS.register(
      "merge_tables", MergeLootTablesModifier.CODEC
   );
}
