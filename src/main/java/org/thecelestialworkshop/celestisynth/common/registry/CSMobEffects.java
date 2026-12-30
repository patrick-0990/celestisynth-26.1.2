package org.thecelestialworkshop.celestisynth.common.registry;

import java.awt.Color;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.mobeffect.CSMobEffect;

public class CSMobEffects {
   public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "celestisynth");
   public static final DeferredHolder<MobEffect, MobEffect> HELLBANE = MOB_EFFECTS.register(
      "hellbane",
      () -> new CSMobEffect(MobEffectCategory.BENEFICIAL, Color.RED.getRGB())
         .addAttributeModifier(Attributes.ATTACK_SPEED, Celestisynth.prefix("hellbane"), 0.5, Operation.ADD_MULTIPLIED_TOTAL)
   );
   public static final DeferredHolder<MobEffect, MobEffect> CURSEBANE = MOB_EFFECTS.register(
      "cursebane", () -> new CSMobEffect(MobEffectCategory.HARMFUL, Color.BLACK.getRGB())
   );
}
