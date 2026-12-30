package org.thecelestialworkshop.celestisynth.common.entity.goals;

import java.util.function.Predicate;
import net.minecraft.world.entity.Mob;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;

public class AnimatedTriggerGoal<T extends Mob & FixedMovesetEntity> extends AnimatedMeleeGoal<T> {
   public final Runnable trigger;

   public AnimatedTriggerGoal(
      T mob,
      int animationAction,
      double animationDuration,
      double attackTimestamp,
      double reachInBlocks,
      Predicate<T> useCondition,
      Predicate<T> resetActionCondition,
      Runnable trigger
   ) {
      super(mob, animationAction, animationDuration, attackTimestamp, reachInBlocks, useCondition, resetActionCondition);
      this.trigger = trigger;
   }

   public AnimatedTriggerGoal(
      T mob, int animationAction, double animationDuration, double attackTimestamp, double reachInBlocks, Predicate<T> useCondition, Runnable trigger
   ) {
      super(mob, animationAction, animationDuration, attackTimestamp, reachInBlocks, useCondition);
      this.trigger = trigger;
   }

   public AnimatedTriggerGoal(T mob, int animationAction, double animationDuration, double attackTimestamp, double reachInBlocks, Runnable trigger) {
      super(mob, animationAction, animationDuration, attackTimestamp, reachInBlocks);
      this.trigger = trigger;
   }

   @Override
   public void tick() {
      this.mob.incrementAnimationTick();
      if (this.mob.getTarget() != null) {
         this.mob.lookAt(this.mob.getTarget(), 180.0F, 180.0F);
         if (this.mob.getAnimationTick() == this.attackTimestamp) {
            this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y(), 0.0);
            this.trigger.run();
         }
      }
   }
}
