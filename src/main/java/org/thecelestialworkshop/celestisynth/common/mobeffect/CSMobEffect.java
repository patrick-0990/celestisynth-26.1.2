package org.thecelestialworkshop.celestisynth.common.mobeffect;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class CSMobEffect extends MobEffect {
   public CSMobEffect(MobEffectCategory pCategory, int pColor) {
      super(pCategory, pColor);
   }

   public boolean applyEffectTick(ServerLevel pLevel, LivingEntity pLivingEntity, int pAmplifier) {
      if (CSMobEffects.CURSEBANE.value() == this) {
         for (int i = 0; i < 36; i++) {
            int j = i * 10;
            Vec3 particleVector = new Vec3(Mth.sin(j) * 3.0F, 0.5, Mth.cos(j) * 3.0F);
            ParticleUtil.sendParticle(pLivingEntity.level(), (SimpleParticleType)CSParticleTypes.KERES_ASH.get(), pLivingEntity.position(), particleVector);
         }
      }

      return super.applyEffectTick(pLevel, pLivingEntity, pAmplifier);
   }
}
