package org.thecelestialworkshop.celestisynth.common.entity.goals;

import net.minecraft.world.entity.PathfinderMob;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;

public class ActionStoppableMoveToTargetGoal<T extends PathfinderMob & FixedMovesetEntity> extends MoveToTargetGoal {
   public final T mob;

   public ActionStoppableMoveToTargetGoal(T pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen, double reach) {
      super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen, reach);
      this.mob = pMob;
   }

   @Override
   public boolean canUse() {
      return super.canUse() && this.mob.hasNoAction();
   }

   @Override
   public boolean canContinueToUse() {
      return super.canContinueToUse() && this.mob.hasNoAction();
   }
}
