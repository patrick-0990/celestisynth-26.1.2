package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SkillCastKeresSmash extends EffectControllerEntity {
   public SkillCastKeresSmash(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Override
   public void tick() {
      super.tick();
      UUID ownerUuid = this.getOwnerUUID();
      Player player = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      if (player != null) {
         if (this.tickCount == 1) {
            CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.KERES_PULSE.get(), 0.0, 0.35, 0.0);
            this.doSmashAttack(player, 3.0, 0.0, 1.0F);
         }

         if (this.tickCount == 6) {
            CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.KERES_PULSE_1.get(), 0.0, -0.35, 0.0);
            this.doSmashAttack(player, 5.0, 1.5, 0.8F);
         }

         if (this.tickCount == 11) {
            CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.KERES_PULSE_2.get(), 0.0, -1.45, 0.0);
            this.remove(RemovalReason.DISCARDED);
            this.doSmashAttack(player, 7.0, 3.0, 0.6F);
         }
      }
   }

   public void doSmashAttack(Player owner, double radius, double out, float multiplier) {
      this.playSound((SoundEvent)CSSoundEvents.STEP.get(), 0.4F, 0.5F);
      Predicate<LivingEntity> filter = targetx -> targetx != owner && this.distanceToSqr(targetx) >= out;
      this.shakeScreensForNearbyPlayers(owner, this.level(), radius, 5, 5, 0.015F);

      for (int i = 0; i < 360; i += 2) {
         ParticleUtil.sendParticle(
            this.level(),
            (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(),
            this.getX() + Mth.sin(i) * radius,
            this.getY(),
            this.getZ() + Mth.cos(i) * radius,
            0.0,
            0.5,
            0.0
         );
      }

      for (LivingEntity target : this.level()
         .getEntitiesOfClass(LivingEntity.class, new AABB(-radius, 0.0, -radius, radius, 4.0, radius).move(this.position()))
         .stream()
         .filter(filter)
         .toList()) {
         target.addEffect(new MobEffectInstance(CSMobEffects.CURSEBANE, 100, 1));
         this.initiateAbilityAttack(owner, target, this.damage * multiplier, AttackHurtTypes.RAPID);
         owner.heal(this.damage * multiplier / 4.0F);
      }
   }
}
