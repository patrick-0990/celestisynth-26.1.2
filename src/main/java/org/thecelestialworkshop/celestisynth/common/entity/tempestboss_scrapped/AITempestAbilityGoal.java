package org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

public abstract class AITempestAbilityGoal extends Goal {
   public final TempestBoss tempest;
   public final int attackId;
   public int chargeTime;

   public AITempestAbilityGoal(TempestBoss tempest, int attackId) {
      this.tempest = tempest;
      this.attackId = attackId;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public boolean canUse() {
      return this.tempest.getAttackState() == this.attackId;
   }

   public void start() {
      this.chargeTime = 0;
   }

   public void tick() {
      LivingEntity target = this.tempest.getTarget();
      if (target != null) {
         Level level = this.tempest.level();
         this.chargeTime++;
         if (target.distanceToSqr(this.tempest) < 4096.0) {
            this.tickAttack(level);
         } else if (this.chargeTime > 0) {
            this.chargeTime = 0;
         }
      }
   }

   public abstract void tickAttack(Level var1);

   public void stop() {
      this.tempest.setAttackState(TempestBoss.NONE);
   }
}
