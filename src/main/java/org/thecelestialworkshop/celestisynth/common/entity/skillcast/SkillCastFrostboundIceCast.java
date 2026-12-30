package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import com.mojang.datafixers.util.Pair;
import java.util.UUID;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SkillCastFrostboundIceCast extends EffectControllerEntity {
   private static final EntityDataAccessor<Integer> CAST_LEVEL = SynchedEntityData.defineId(SkillCastFrostboundIceCast.class, EntityDataSerializers.INT);

   public SkillCastFrostboundIceCast(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Override
   public void tick() {
      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      Pair<SoundEvent, SoundEvent> sound = Pair.of((SoundEvent)CSSoundEvents.ICE_CAST.get(), SoundEvents.PLAYER_HURT_FREEZE);
      ParticleType<?> particle = ParticleTypes.SNOWFLAKE;
      CSVisualType impact = (CSVisualType)CSVisualTypes.FROSTBOUND_ICE_CAST.get();
      if (this.tickCount == 1 && this.getCastLevel() > 0) {
         this.playSound((SoundEvent)sound.getFirst());

         for (int i = 0; i < 360; i += 2) {
            double xI = Mth.sin(i) * 3.0F;
            double zI = Mth.cos(i) * 3.0F;
            ParticleUtil.sendParticles(this.level(), particle, this.getX() + xI, this.getY(), this.getZ() + zI, 1, -xI / 8.0, 0.0, -zI / 8.0);
         }
      }

      if (this.tickCount == 5 && this.getCastLevel() > 0 && !this.level().isClientSide()) {
         SkillCastFrostboundIceCast frostboundIceCast = (SkillCastFrostboundIceCast)((EntityType)CSEntityTypes.FROSTBOUND_ICE_CAST.get()).create(this.level(), EntitySpawnReason.TRIGGERED);
         float aX = this.getAngleX();
         float aZ = this.getAngleZ();
         int floorPos = this.getFloorPositionUnderPlayerYLevel(this.level(), this.blockPosition().offset((int)aX, 0, (int)aZ));
         frostboundIceCast.setOwnerUUID(ownerUuid);
         frostboundIceCast.setOriginItem(this.getOriginItem());
         frostboundIceCast.setCastLevel(this.getCastLevel() - 1);
         frostboundIceCast.setAngleX(aX);
         frostboundIceCast.setAngleZ(aZ);
         frostboundIceCast.snapTo(this.getX() + aX, floorPos + 2, this.getZ() + aZ);
         frostboundIceCast.damage = this.damage;
         this.level().addFreshEntity(frostboundIceCast);
      }

      if (this.tickCount == 20 && this.getCastLevel() > 0) {
         CSEffectEntity.createInstance(ownerPlayer, this, impact, 0.0, 0.5, 0.0);

         for (int i = 0; i < 360; i += 4) {
            double xI = Mth.sin(i) * 3.0F;
            double zI = Mth.cos(i) * 3.0F;
            ParticleUtil.sendParticles(this.level(), particle, this.getX(), this.getY() - 1.0, this.getZ(), 1, xI / 10.0, 0.3, zI / 10.0);
         }

         double range = 1.0;

         for (Entity entityBatch : this.level()
            .getEntitiesOfClass(
               Entity.class,
               new AABB(this.getX() + range, this.getY() + range * 3.0, this.getZ() + range, this.getX() - range, this.getY(), this.getZ() - range)
            )) {
            if (entityBatch instanceof LivingEntity target && target != ownerPlayer && target.isAlive()) {
               this.initiateAbilityAttack(ownerPlayer, target, this.damage, AttackHurtTypes.NO_KB);
               target.setDeltaMovement(0.0, 0.5, 0.0);
               CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setFrostbound(200));
               target.playSound((SoundEvent)sound.getSecond());
            }
         }

         this.shakeScreensForNearbyPlayers(ownerPlayer, this.level(), 15.0, 20, 15, 0.02F);
      }

      if (this.tickCount == 60) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CAST_LEVEL, 0);
   }

   public void setCastLevel(int castLevel) {
      this.entityData.set(CAST_LEVEL, castLevel);
   }

   public int getCastLevel() {
      return (Integer)this.entityData.get(CAST_LEVEL);
   }
}
