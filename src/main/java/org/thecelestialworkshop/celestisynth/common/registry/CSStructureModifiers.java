package org.thecelestialworkshop.celestisynth.common.registry;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.neoforge.common.world.StructureSettingsBuilder;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder;
import net.neoforged.neoforge.common.world.StructureModifier.Phase;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public class CSStructureModifiers {
   public static final Codec<HolderSet<Structure>> LIST_CODEC = RegistryCodecs.homogeneousList(Registries.STRUCTURE, Structure.DIRECT_CODEC);
   public static final DeferredRegister<MapCodec<? extends StructureModifier>> STRUCTURE_MODIFIER_SERIALIZERS = DeferredRegister.create(
      Keys.STRUCTURE_MODIFIER_SERIALIZERS, "celestisynth"
   );
   public static final DeferredHolder<MapCodec<? extends StructureModifier>, MapCodec<CSStructureModifiers.AddSpawnsStructureModifier>> ADD_SPAWNS_STRUCTURE_CODEC = STRUCTURE_MODIFIER_SERIALIZERS.register(
      "add_spawns",
      () -> RecordCodecBuilder.mapCodec(
         builder -> builder.group(
               LIST_CODEC.fieldOf("structure").forGetter(CSStructureModifiers.AddSpawnsStructureModifier::structures),
               Codec.either(SpawnerData.CODEC.listOf(), SpawnerData.CODEC)
                  .xmap(
                     either -> (List)either.map(Function.identity(), List::of),
                     list -> list.size() == 1 ? Either.right((SpawnerData)list.get(0)) : Either.left(list)
                  )
                  .fieldOf("spawners")
                  .forGetter(CSStructureModifiers.AddSpawnsStructureModifier::spawners)
            )
            .apply(builder, CSStructureModifiers.AddSpawnsStructureModifier::new)
      )
   );
   public static final DeferredHolder<MapCodec<? extends StructureModifier>, MapCodec<CSStructureModifiers.AddSpawnsStructureTagModifier>> ADD_SPAWNS_STRUCTURE_TAG_CODEC = STRUCTURE_MODIFIER_SERIALIZERS.register(
      "add_spawns_tag",
      () -> RecordCodecBuilder.mapCodec(
         builder -> builder.group(
               TagKey.codec(Registries.STRUCTURE).fieldOf("structure_tags").forGetter(CSStructureModifiers.AddSpawnsStructureTagModifier::structureTag),
               Codec.either(SpawnerData.CODEC.listOf(), SpawnerData.CODEC)
                  .xmap(
                     either -> (List)either.map(Function.identity(), List::of),
                     list -> list.size() == 1 ? Either.right((SpawnerData)list.get(0)) : Either.left(list)
                  )
                  .fieldOf("spawners")
                  .forGetter(CSStructureModifiers.AddSpawnsStructureTagModifier::spawners)
            )
            .apply(builder, CSStructureModifiers.AddSpawnsStructureTagModifier::new)
      )
   );

   public record AddSpawnsStructureModifier(HolderSet<Structure> structures, List<SpawnerData> spawners) implements StructureModifier {
      public void modify(Holder<Structure> structure, Phase phase, Builder builder) {
         if (phase == Phase.ADD && this.structures.contains(structure)) {
            StructureSettingsBuilder structureSettings = builder.getStructureSettings();

            for (SpawnerData spawner : this.spawners) {
               EntityType<?> type = spawner.type;
               structureSettings.getOrAddSpawnOverrides(type.getCategory()).addSpawn(spawner);
            }
         }
      }

      public MapCodec<? extends StructureModifier> codec() {
         return (MapCodec<? extends StructureModifier>)CSStructureModifiers.ADD_SPAWNS_STRUCTURE_CODEC.get();
      }
   }

   public record AddSpawnsStructureTagModifier(TagKey<Structure> structureTag, List<SpawnerData> spawners) implements StructureModifier {
      public void modify(Holder<Structure> structure, Phase phase, Builder builder) {
         if (phase == Phase.ADD && structure.is(this.structureTag)) {
            StructureSettingsBuilder structureSettings = builder.getStructureSettings();

            for (SpawnerData spawner : this.spawners) {
               EntityType<?> type = spawner.type;
               structureSettings.getOrAddSpawnOverrides(type.getCategory()).addSpawn(spawner);
            }
         }
      }

      public MapCodec<? extends StructureModifier> codec() {
         return (MapCodec<? extends StructureModifier>)CSStructureModifiers.ADD_SPAWNS_STRUCTURE_TAG_CODEC.get();
      }
   }
}
