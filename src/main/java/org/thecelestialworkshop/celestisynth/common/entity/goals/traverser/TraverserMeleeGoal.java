package org.thecelestialworkshop.celestisynth.common.entity.goals.traverser;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class TraverserMeleeGoal extends Goal {
   public final Traverser mob;
   public final double reach;
   public boolean hasHit;
   public int tickCount;

   public TraverserMeleeGoal(Traverser mob, double reach) {
      this.mob = mob;
      this.reach = reach;
   }

   public boolean canUse() {
      return this.mob.hasNoAction() && this.mob.getTarget() != null && this.mob.distanceTo(this.mob.getTarget()) <= this.mob.getAttackReachInBlocks();
   }

   public boolean canContinueToUse() {
      return (this.mob.hasNoAction() || this.mob.getAction() == 1) && this.tickCount <= 10;
   }

   public void start() {
      this.tickCount = 0;
      this.hasHit = false;
      this.mob.setAction(1);
   }

   public void tick() {
      super.tick();
      this.tickCount++;
      if (this.mob.getTarget() != null) {
         if (this.tickCount == 2 && this.mob.distanceTo(this.mob.getTarget()) <= this.mob.getAttackReachInBlocks()) {
            boolean flag = this.mob
               .getTarget()
               .hurtServer(getServerLevel(this.mob), this.mob.damageSources().mobAttack(this.mob), (float)this.mob.getAttribute(Attributes.ATTACK_DAMAGE).getValue());
            if (flag) {
               this.hasHit = true;
            }
         }

         if (this.tickCount == 5) {
            Vec3 retreatVector = this.mob.position().subtract(this.mob.getTarget().position()).normalize().scale(2.0);
            this.mob.setDeltaMovement(retreatVector.x(), this.mob.getDeltaMovement().y(), retreatVector.z());
            if (this.mob.level() instanceof ServerLevel server) {
               server.playSeededSound(
                  null,
                  this.mob,
                  BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WITHER_SHOOT),
                  SoundSource.HOSTILE,
                  0.6F,
                  0.5F,
                  server.getRandom().nextLong()
               );
            }
         }

         if (this.tickCount >= 5 && this.tickCount <= 8) {
            for (int i = 0; i < 10; i++) {
               ParticleUtil.sendParticle(
                  this.mob.level(),
                  (SimpleParticleType)CSParticleTypes.KERES_ASH.get(),
                  this.mob
                     .position()
                     .add(this.mob.getRandom().nextGaussian() * 0.1F, this.mob.getRandom().nextGaussian() * 0.1F, this.mob.getRandom().nextGaussian() * 0.1F),
                  new Vec3(0.0, 0.2, 0.0)
               );
            }
         }

         if (this.tickCount >= 7 && this.hasHit) {
            this.mob.throwSlash();
         }
      }
   }

   public void stop() {
      this.tickCount = 0;
      this.hasHit = false;
      this.mob.resetAction();
   }
}
