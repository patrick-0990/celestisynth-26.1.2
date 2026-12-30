package org.thecelestialworkshop.celestisynth.common.entity.goals.traverser;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class TraverserJumpGoal extends Goal {
   public Traverser mob;
   public int tickCount;

   public TraverserJumpGoal(Traverser mob) {
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.getAction() == 4;
   }

   public boolean canContinueToUse() {
      return this.mob.getAction() == 4 && this.tickCount < 15;
   }

   public void start() {
      this.tickCount = 0;
      if (this.mob.getTarget() != null) {
         this.mob.setOnGround(false);
         Vec3 vector = this.mob.position().subtract(this.mob.getTarget().position()).normalize().scale(1.5);
         this.mob.setDeltaMovement(new Vec3(vector.x(), 0.0, vector.z()).add(0.0, 0.8, 0.0).yRot((float)(this.mob.getRandom().nextGaussian() * 360.0)));
      }
   }

   public void tick() {
      super.tick();
      this.tickCount++;
      if (this.mob.getTarget() != null && !this.mob.onGround() && this.tickCount >= 7 && this.tickCount <= 13) {
         this.mob.throwSlash();
      }

      if (this.mob.onGround()) {
         this.mob.resetAction();
      } else {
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
   }

   public void stop() {
      this.tickCount = 0;
      this.mob.resetAction();
   }
}
