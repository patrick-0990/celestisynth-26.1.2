package org.thecelestialworkshop.celestisynth.api.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public record TieredItemStats(Map<Attribute, TieredItemStats.AttributeModifierCodecHolder> modifiers) {
   public static final Codec<TieredItemStats> CODEC = RecordCodecBuilder.create(
      inst -> inst.group(
            Codec.unboundedMap(BuiltInRegistries.ATTRIBUTE.byNameCodec(), TieredItemStats.AttributeModifierCodecHolder.CODEC)
               .fieldOf("modifiers")
               .forGetter(TieredItemStats::modifiers)
         )
         .apply(inst, TieredItemStats::new)
   );

   public record AttributeModifierCodecHolder(double modAmount, Operation modOperation) {
      public static final Codec<TieredItemStats.AttributeModifierCodecHolder> CODEC = RecordCodecBuilder.create(
         inst -> inst.group(
               Codec.DOUBLE.fieldOf("modAmount").forGetter(TieredItemStats.AttributeModifierCodecHolder::modAmount),
               Codec.STRING.xmap(Operation::valueOf, Enum::name).fieldOf("modOperation").forGetter(TieredItemStats.AttributeModifierCodecHolder::modOperation)
            )
            .apply(inst, TieredItemStats.AttributeModifierCodecHolder::new)
      );
   }
}
