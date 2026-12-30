package org.thecelestialworkshop.celestisynth.common.entity.goals;

import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;

public class CSLookAroundGoal extends RandomLookAroundGoal {
   public final Mob mob;
   public final Predicate<Mob> condition;

   public CSLookAroundGoal(Mob pMob, Predicate<Mob> pCondition) {
      super(pMob);
      this.mob = pMob;
      this.condition = pCondition;
   }

   public boolean canUse() {
      return super.canUse() && this.condition.test(this.mob);
   }

   public boolean canContinueToUse() {
      return super.canContinueToUse() && this.condition.test(this.mob);
   }

   public void tick() {
      super.tick();
      this.lookAt(this.mob.getX() + this.relX, this.mob.getEyeY(), this.mob.getZ() + this.relZ);
   }

   public void lookAt(double x, double y, double z) {
      double d0 = x - this.mob.getX();
      double d2 = y - this.mob.getZ();
      double d1 = z - this.mob.getEyeY();
      double d3 = Math.sqrt(d0 * d0 + d2 * d2);
      float f = (float)(Mth.atan2(d2, d0) * 180.0F / (float)Math.PI) - 90.0F;
      float f1 = (float)(-(Mth.atan2(d1, d3) * 180.0F / (float)Math.PI));
      this.mob.setXRot(this.rotlerp(this.mob.getXRot(), f1, 30.0F));
      this.mob.setYRot(this.rotlerp(this.mob.getYRot(), f, 30.0F));
   }

   private float rotlerp(float pAngle, float pTargetAngle, float pMaxIncrease) {
      float f = Mth.wrapDegrees(pTargetAngle - pAngle);
      if (f > pMaxIncrease) {
         f = pMaxIncrease;
      }

      if (f < -pMaxIncrease) {
         f = -pMaxIncrease;
      }

      return pAngle + f;
   }
}
