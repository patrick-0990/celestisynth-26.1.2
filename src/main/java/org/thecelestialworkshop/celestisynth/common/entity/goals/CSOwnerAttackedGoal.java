package org.thecelestialworkshop.celestisynth.common.entity.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.thecelestialworkshop.celestisynth.util.EntityUtil;

public class CSOwnerAttackedGoal<T extends Mob & OwnableEntity> extends TargetGoal {
   private final T ownable;
   private LivingEntity ownerLastHurtBy;
   private int timestamp;

   public CSOwnerAttackedGoal(T ownable) {
      super(ownable, false);
      this.ownable = ownable;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      if (this.ownable.getOwner() != null) {
         LivingEntity livingentity = this.ownable.getOwner();
         if (livingentity == null) {
            return false;
         }

         this.ownerLastHurtBy = livingentity.getLastHurtByMob();
         int i = livingentity.getLastHurtByMobTimestamp();
         return i != this.timestamp && this.canAttack(this.ownerLastHurtBy, EntityUtil.isValidTargetForOwnableCondition(this.ownable));
      } else {
         return false;
      }
   }

   public void start() {
      this.mob.setTarget(this.ownerLastHurtBy);
      LivingEntity livingentity = this.ownable.getOwner();
      if (livingentity != null) {
         this.timestamp = livingentity.getLastHurtByMobTimestamp();
      }

      super.start();
   }
}
