package org.thecelestialworkshop.celestisynth.common.entity.goals;

import java.util.function.Predicate;
import net.minecraft.world.entity.Mob;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;

public class AnimatedMultiTriggerGoal<T extends Mob & FixedMovesetEntity> extends AnimatedMeleeGoal<T> {
   public final AnimatedMultiTriggerGoal.Triggerable[] triggers;

   public AnimatedMultiTriggerGoal(
      T mob,
      int animationAction,
      double animationDuration,
      double reachInBlocks,
      Predicate<T> useCondition,
      Predicate<T> resetActionCondition,
      AnimatedMultiTriggerGoal.Triggerable... trigger
   ) {
      super(mob, animationAction, animationDuration, 0.0, reachInBlocks, useCondition, resetActionCondition);
      this.triggers = trigger;
   }

   public AnimatedMultiTriggerGoal(
      T mob, int animationAction, double animationDuration, double reachInBlocks, Predicate<T> useCondition, AnimatedMultiTriggerGoal.Triggerable... trigger
   ) {
      super(mob, animationAction, animationDuration, 0.0, reachInBlocks, useCondition);
      this.triggers = trigger;
   }

   public AnimatedMultiTriggerGoal(T mob, int animationAction, double animationDuration, double reachInBlocks, AnimatedMultiTriggerGoal.Triggerable... trigger) {
      super(mob, animationAction, animationDuration, 0.0, reachInBlocks);
      this.triggers = trigger;
   }

   @Override
   public void tick() {
      this.mob.incrementAnimationTick();
      if (this.mob.getTarget() != null) {
         this.mob.lookAt(this.mob.getTarget(), 180.0F, 180.0F);

         for (AnimatedMultiTriggerGoal.Triggerable triggerable : this.triggers) {
            if (this.mob.getAnimationTick() == triggerable.timeStamp()) {
               triggerable.run();
            }
         }
      }
   }

   public record Triggerable(int timeStamp, Runnable trigger) {
      public void run() {
         this.trigger.run();
      }
   }
}
