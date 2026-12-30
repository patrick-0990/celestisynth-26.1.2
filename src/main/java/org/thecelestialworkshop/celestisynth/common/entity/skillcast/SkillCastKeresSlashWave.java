package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresShadow;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresSlash;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SkillCastKeresSlashWave extends EffectControllerEntity {
   public int lifespan = 15;
   public boolean hasMultishot = false;

   public SkillCastKeresSlashWave(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Override
   public void tick() {
      super.tick();
      Player player = this.getOwnerUUID() == null ? null : this.level().getPlayerByUUID(this.getOwnerUUID());
      if (player == null) {
         this.remove(RemovalReason.DISCARDED);
      } else {
         this.snapTo(player.position());
         if (this.lifespan > 0) {
            player.playSound((SoundEvent)CSSoundEvents.SLASH_WATER.get(), 0.1F, (float)(1.5 + player.getRandom().nextDouble() * 0.5));
         }

         for (int i = 0; i < 22.5; i++) {
            Vec3 particleDir = Vec3.ZERO.add(Mth.sin(i), Mth.cos(i), 0.0).scale(0.9);
            Vec3 rotated = particleDir.xRot(-player.getXRot() * (float) (Math.PI / 180.0)).yRot(-player.getYRot() * (float) (Math.PI / 180.0));
            ParticleUtil.sendParticle(
               this.level(), (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(), player.getEyePosition().add(player.getLookAngle().scale(2.0)), rotated
            );
         }

         if (!this.level().isClientSide()) {
            List<Float> angles = new ArrayList();
            angles.add(0.0F);
            if (this.hasMultishot) {
               angles.add(10.0F);
               angles.add(-10.0F);
            }

            for (float angle : angles) {
               KeresSlash slash = new KeresSlash((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_SLASH.get(), player, this.level());
               Vec3 vec31 = player.getUpVector(1.0F);
               Quaternionf quaternionf = new Quaternionf().setAngleAxis(angle * (float) (Math.PI / 180.0), vec31.x, vec31.y, vec31.z);
               Vec3 vec3 = player.getViewVector(1.0F);
               Vector3f shootAngle = vec3.toVector3f().rotate(quaternionf);
               slash.setRoll((float)(this.random.nextGaussian() * 360.0));
               slash.snapTo(this.position().add(0.0, 1.0, 0.0));
               slash.baseDamage = this.damage;
               slash.shoot(shootAngle.x, shootAngle.y, shootAngle.z, 6.0F, 0.0F);
               this.level().addFreshEntity(slash);
            }

            if (this.random.nextInt(this.hasMultishot ? 2 : 3) == 0) {
               KeresShadow shadow = new KeresShadow((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_SHADOW.get(), player, this.level());
               shadow.snapTo(player.getX(), shadow.getY() - 1.0, player.getZ());
               shadow.shootFromRotation(
                  player, (float)(this.level().getRandom().nextGaussian() * 180.0), -15.0F - (float)(this.level().getRandom().nextDouble() * 75.0), 0.0F, 1.0F, 0.0F
               );
               shadow.setDeltaMovement(this.level().getRandom().nextGaussian() * 0.25, 0.4, this.level().getRandom().nextGaussian() * 0.25);
               shadow.damage = this.damage * 2.0F;
               this.level().addFreshEntity(shadow);
            }
         }

         if (this.tickCount > this.lifespan) {
            this.remove(RemovalReason.DISCARDED);
         }
      }
   }
}
