package org.thecelestialworkshop.celestisynth.common.enchantments;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageSources;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public record PulsationEffect() implements EnchantmentEntityEffect {
   public static final MapCodec<PulsationEffect> CODEC = MapCodec.unit(new PulsationEffect());

   public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 origin) {
      if (item.owner() instanceof LivingEntity attacker) {
         int rngData = attacker.getRandom().nextInt(3) + 1;
         if (rngData <= enchantmentLevel) {
            Vec3 targetPos = new Vec3(target.getX(), attacker.getEyeY(), target.getZ());
            Vec3 distPos = targetPos.subtract(attacker.getEyePosition());
            double xRandom = attacker.getRandom().nextGaussian() * 0.1;
            double yRandom = attacker.getRandom().nextGaussian() * 0.1;
            double zRandom = attacker.getRandom().nextGaussian() * 0.1;
            Vec3 finalPos = targetPos.subtract(distPos.scale(0.25)).add(xRandom, yRandom, zRandom);
            ParticleUtil.sendParticle(attacker.level(), (SimpleParticleType)CSParticleTypes.PULSATION.get(), finalPos.x(), finalPos.y(), finalPos.z());
            target.hurt(CSDamageSources.instance(target.level()).pulsation(attacker), 4.0F + (enchantmentLevel - 1) * 1.2F);
            target.playSound((SoundEvent)CSSoundEvents.SWORD_CLASH.get(), 0.5F, 1.0F + (float)(attacker.getRandom().nextGaussian() * 0.25));
            if (target instanceof LivingEntity living) {
               living.knockback(
                  1.0 + (enchantmentLevel - 1) * 0.5,
                  Mth.sin(attacker.getYRot() * (float) (Math.PI / 180.0)),
                  -Mth.cos(attacker.getYRot() * (float) (Math.PI / 180.0))
               );
            }
         }
      }
   }

   public MapCodec<? extends EnchantmentEntityEffect> codec() {
      return CODEC;
   }
}
