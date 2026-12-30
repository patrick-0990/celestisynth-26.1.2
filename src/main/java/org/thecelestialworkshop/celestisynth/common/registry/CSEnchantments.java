package org.thecelestialworkshop.celestisynth.common.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.enchantments.PulsationEffect;

public class CSEnchantments {
   public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENTITY_EFFECTS = DeferredRegister.create(
      Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, "celestisynth"
   );
   public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<PulsationEffect>> PULSATION_EFFECT = ENTITY_EFFECTS.register(
      "pulsation", () -> PulsationEffect.CODEC
   );
   public static final ResourceKey<Enchantment> PULSATION = ResourceKey.create(Registries.ENCHANTMENT, Celestisynth.prefix("pulsation"));

   public static void bootstrap(BootstrapContext<Enchantment> context) {
      HolderGetter<Item> items = context.lookup(Registries.ITEM);
      context.register(
         PULSATION,
         Enchantment.enchantment(
               Enchantment.definition(
                  items.getOrThrow(ItemTags.WEAPON_ENCHANTABLE),
                  2,
                  3,
                  Enchantment.dynamicCost(15, 9),
                  Enchantment.dynamicCost(65, 9),
                  4,
                  new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND}
               )
            )
            .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM, new PulsationEffect())
            .build(PULSATION.identifier())
      );
   }
}
