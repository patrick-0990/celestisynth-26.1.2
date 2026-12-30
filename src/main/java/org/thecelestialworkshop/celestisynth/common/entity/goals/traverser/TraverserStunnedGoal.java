package org.thecelestialworkshop.celestisynth.common.entity.goals.traverser;

import net.minecraft.world.entity.ai.goal.Goal;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;

public class TraverserStunnedGoal extends Goal {
   public Traverser mob;
   public int tickCount;

   public TraverserStunnedGoal(Traverser mob) {
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.getAction() == 5;
   }

   public boolean canContinueToUse() {
      return this.mob.getAction() == 5 && this.tickCount < 20;
   }

   public void start() {
      this.tickCount = 0;
   }

   public void tick() {
      super.tick();
      this.tickCount++;
      this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y(), 0.0);
   }

   public void stop() {
      this.tickCount = 0;
      this.mob.resetAction();
   }
}
