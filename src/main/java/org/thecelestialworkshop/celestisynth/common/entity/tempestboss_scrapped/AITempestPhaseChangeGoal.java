package org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class AITempestPhaseChangeGoal extends AITempestAbilityGoal {
   public int chargeTime;

   public AITempestPhaseChangeGoal(TempestBoss tempest) {
      super(tempest, TempestBoss.PHASE_TRANSITION_DASH_1);
   }

   @Override
   public void tickAttack(Level level) {
      if (this.chargeTime == 40 && !level.isClientSide()) {
         level.addFreshEntity(EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED));
      }

      if (this.chargeTime >= 80) {
         this.tempest.cyclePhase();
         this.stop();
      }
   }
}
