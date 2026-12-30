package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class SkillCastAquafloraCamera extends Projectile {
   public SkillCastAquafloraCamera(EntityType<? extends SkillCastAquafloraCamera> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.noPhysics = true;
   }

   public void tick() {
      super.tick();
      if (!this.isRemoved() && this.getOwner() != null) {
         this.snapTo(this.position().add(0.0, 0.1, 0.0));
      }

      if (this.tickCount >= 120) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   public boolean isNoGravity() {
      return true;
   }

   protected void defineSynchedData(Builder builder) {
   }
}
