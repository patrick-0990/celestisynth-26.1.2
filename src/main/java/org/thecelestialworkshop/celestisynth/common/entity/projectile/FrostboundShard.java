package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageSources;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class FrostboundShard extends ThrowableProjectile {
   public FrostboundShard(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public FrostboundShard(EntityType<? extends ThrowableProjectile> pEntityType, double pX, double pY, double pZ, Level pLevel) {
      super(pEntityType, pX, pY, pZ, pLevel);
   }

   public FrostboundShard(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
   }

   public void tick() {
      super.tick();

      for (int i = 1; i < 5; i++) {
         double xx = this.random.nextGaussian() * 0.02;
         double yy = this.random.nextGaussian() * 0.02;
         double zz = this.random.nextGaussian() * 0.02;
         ParticleUtil.sendParticle(this.level(), ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1.0, this.getZ(), xx, yy, zz);
      }
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (pResult.getEntity() instanceof LivingEntity target && pResult.getEntity() != this.getOwner()) {
         CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setFrostbound(data.getFrostbound() + 20));
         if (this.getOwner() instanceof Player player) {
            target.hurt(CSDamageSources.instance(this.level()).rapidPlayerAttack(player), 2.0F);
         } else {
            target.hurt(CSDamageSources.instance(this.level()).rapidPlayerAttack(), 2.0F);
         }

         for (int i = 1; i < 65; i++) {
            this.playSound(SoundEvents.PLAYER_HURT_FREEZE, 0.15F, 0.7F + this.random.nextFloat());
            double xx = this.random.nextGaussian() * 0.08;
            double yy = this.random.nextGaussian() * 0.08;
            double zz = this.random.nextGaussian() * 0.08;
            ParticleUtil.sendParticle(this.level(), ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), xx, yy, zz);
         }

         this.remove(RemovalReason.DISCARDED);
      }
   }

   protected void defineSynchedData(Builder builder) {
   }
}
