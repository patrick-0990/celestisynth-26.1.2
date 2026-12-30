package org.thecelestialworkshop.celestisynth.common.entity.goals;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class CSLookAtTargetGoal extends Goal {
   public final Mob mob;

   public CSLookAtTargetGoal(Mob pMob) {
      this.mob = pMob;
   }

   public boolean canUse() {
      return this.mob.getTarget() != null;
   }

   public boolean canContinueToUse() {
      return this.mob.getTarget() != null;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.mob.getTarget() != null) {
         this.mob.lookAt(this.mob.getTarget(), 180.0F, 180.0F);
         this.mob.getLookControl().setLookAt(this.mob.getTarget().getX(), this.mob.getTarget().getEyeY(), this.mob.getTarget().getZ(), 180.0F, 180.0F);
      }
   }
}
