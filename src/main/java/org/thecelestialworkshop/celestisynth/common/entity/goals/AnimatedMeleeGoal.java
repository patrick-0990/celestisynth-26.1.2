package org.thecelestialworkshop.celestisynth.common.entity.goals;

import java.util.function.Predicate;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;

public class AnimatedMeleeGoal<T extends Mob & FixedMovesetEntity> extends Goal {
   public final T mob;
   public final int animationAction;
   public final double animationDuration;
   public final double attackTimestamp;
   public final double reachInBlocks;
   public final Predicate<T> useCondition;
   public final Predicate<T> resetActionCondition;

   public AnimatedMeleeGoal(
      T mob,
      int animationAction,
      double animationDuration,
      double attackTimestamp,
      double reachInBlocks,
      Predicate<T> useCondition,
      Predicate<T> resetActionCondition
   ) {
      this.mob = mob;
      this.animationAction = animationAction;
      this.animationDuration = animationDuration;
      this.attackTimestamp = attackTimestamp;
      this.reachInBlocks = reachInBlocks;
      this.useCondition = useCondition;
      this.resetActionCondition = resetActionCondition;
   }

   public AnimatedMeleeGoal(T mob, int animationAction, double animationDuration, double attackTimestamp, double reachInBlocks, Predicate<T> useCondition) {
      this(mob, animationAction, animationDuration, attackTimestamp, reachInBlocks, useCondition, m -> true);
   }

   public AnimatedMeleeGoal(T mob, int animationAction, double animationDuration, double attackTimestamp, double reachInBlocks) {
      this(mob, animationAction, animationDuration, attackTimestamp, reachInBlocks, m -> true);
   }

   public boolean canUse() {
      return this.useCondition.test(this.mob)
         && this.mob.hasNoAction()
         && this.mob.getTarget() != null
         && this.mob.distanceTo(this.mob.getTarget()) <= this.reachInBlocks + this.mob.getTarget().getBbWidth();
   }

   public boolean canContinueToUse() {
      return (this.mob.hasNoAction() || this.mob.getAction() == this.animationAction) && this.mob.getAnimationTick() < this.animationDuration;
   }

   public void start() {
      this.mob.resetAnimationTick();
      this.mob.setAction(this.animationAction);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      this.mob.incrementAnimationTick();
      if (this.mob.getTarget() != null) {
         this.mob.lookAt(this.mob.getTarget(), 180.0F, 180.0F);
         if (this.mob.getAnimationTick() == this.attackTimestamp) {
            this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y(), 0.0);
            if (this.mob.distanceTo(this.mob.getTarget()) <= this.reachInBlocks + this.mob.getTarget().getBbWidth()) {
               this.mob.doHurtTarget(getServerLevel(this.mob), this.mob.getTarget());
            }
         }
      }
   }

   public void stop() {
      this.mob.resetAnimationTick();
      if (this.resetActionCondition.test(this.mob)) {
         this.mob.resetAction();
      }
   }
}
