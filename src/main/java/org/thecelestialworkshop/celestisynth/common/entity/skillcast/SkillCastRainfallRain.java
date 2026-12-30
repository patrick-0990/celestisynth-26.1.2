package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SkillCastRainfallRain extends EffectControllerEntity {
   public BlockPos targetPos = null;
   public boolean isMultishot = false;
   public double baseDamage = 1.0;

   public SkillCastRainfallRain(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.targetPos == null) {
         this.remove(RemovalReason.DISCARDED);
      }

      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      if (this.tickCount == 1) {
         CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.RAINFALL_RAIN.get(), 0.0, 0.0, 0.0);
      }

      if (this.tickCount >= 20 && this.tickCount <= 40 && this.tickCount % 2 == 0) {
         this.level()
            .playSound(
               null,
               this.targetPos.getX(),
               this.targetPos.getY(),
               this.targetPos.getZ(),
               (SoundEvent)CSSoundEvents.LASER_SHOOT.get(),
               SoundSource.PLAYERS,
               0.05F,
               1.2F + this.random.nextFloat()
            );
         DoubleArrayList angles = new DoubleArrayList();
         angles.add(1.0);
         if (this.isMultishot) {
            angles.add(-5.0);
            angles.add(5.0);
         }

         DoubleListIterator expansionMultiplier = angles.iterator();

         while (expansionMultiplier.hasNext()) {
            double angle = (Double)expansionMultiplier.next();
            double rx = (-5 + this.random.nextInt(10)) * angle;
            double rz = (-5 + this.random.nextInt(10)) * angle;
            BlockPos floor = this.getFloor(this.targetPos.getX() + rx, this.targetPos.getZ() + rz);
            double finalDistX = floor.getX() - this.getX();
            double finalDistZ = floor.getZ() - this.getZ();
            double finalDistY = floor.getY() - this.getY();
            if (!this.level().isClientSide()) {
               RainfallArrow rainfallArrow = new RainfallArrow(this.level(), ownerPlayer);
               rainfallArrow.setOwner(ownerPlayer);
               rainfallArrow.snapTo(this.position());
               rainfallArrow.pickup = Pickup.CREATIVE_ONLY;
               rainfallArrow.setOrigin(this.position().add(0.0, 1.75, 0.0));
               rainfallArrow.setPierceLevel((byte)3);
               rainfallArrow.setBaseDamage(this.baseDamage);
               rainfallArrow.setImbueQuasar(false);
               rainfallArrow.shoot(finalDistX, finalDistY, finalDistZ, 3.0F, 0.0F);
               this.level().addFreshEntity(rainfallArrow);
            }
         }
      }

      if (this.tickCount >= 50) {
         int amount = 125;
         float expansionMultiplier = 1.0F;

         for (int i = 0; i < amount; i++) {
            float offX = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            float offY = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            float offZ = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            ParticleUtil.sendParticles(this.level(), ParticleTypes.SCULK_SOUL, this.getX(), this.getY(), this.getZ(), 0, offX, offY, offZ);
         }

         this.remove(RemovalReason.DISCARDED);
      }
   }

   public BlockPos getFloor(double x, double z) {
      MutableBlockPos mutablePos = new MutableBlockPos(x, this.getY(), z);

      do {
         mutablePos.move(Direction.DOWN);
      } while (mutablePos.getY() > this.level().getMinBuildHeight() && this.level().getBlockState(mutablePos).isPathfindable(PathComputationType.LAND));

      return new BlockPos(mutablePos.getX(), mutablePos.getY(), mutablePos.getZ());
   }

   @Override
   public void remove(RemovalReason pReason) {
      double range = 12.0;

      for (Entity entityBatch : this.level()
         .getEntitiesOfClass(
            Entity.class,
            new AABB(this.getX() + range, this.getY() + range, this.getZ() + range, this.getX() - range, this.getY() - range, this.getZ() - range)
         )) {
         if (entityBatch instanceof CSEffectEntity effect && effect.getToFollow() == this) {
            effect.remove(RemovalReason.DISCARDED);
         }
      }

      super.remove(pReason);
   }
}
