package org.thecelestialworkshop.celestisynth.common.entity.goals.star_monolith;

import java.util.List;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.entity.base.MonolithSummonedEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.MonolithRunes;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;

public class StarMonolithSpikeGoal extends Goal {
   public StarMonolith mob;

   public StarMonolithSpikeGoal(StarMonolith mob) {
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.getRune() == MonolithRunes.BLOOD_RUNE && !this.getTargets().isEmpty();
   }

   public boolean canContinueToUse() {
      return this.mob.getRune() == MonolithRunes.BLOOD_RUNE && this.mob.getAnimationTick() < 20;
   }

   public void tick() {
      super.tick();
      this.mob.incrementAnimationTick();
      if (this.mob.getAnimationTick() == 5) {
         this.getTargets().forEach(target -> {
            this.mob.initiateAbilityAttack(this.mob, target, (float)this.mob.getAttribute(Attributes.ATTACK_DAMAGE).getValue(), AttackHurtTypes.RAPID);
            target.setDeltaMovement(target.position().subtract(this.mob.position()).normalize().multiply(4.0, 0.0, 4.0));
         });
      }
   }

   public List<LivingEntity> getTargets() {
      return this.mob.level().getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate(1.0, 0.0, 1.0), this::targetFilter);
   }

   public boolean targetFilter(LivingEntity target) {
      return target != this.mob && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target) && !(target instanceof StarMonolith)
         ? !(target instanceof MonolithSummonedEntity monolithSummon && monolithSummon.getMonolith() == this.mob)
         : false;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void start() {
      this.mob.resetAnimationTick();
      this.mob.setAction(1);
   }

   public void stop() {
      this.mob.resetAnimationTick();
      this.mob.resetAction();
   }
}
