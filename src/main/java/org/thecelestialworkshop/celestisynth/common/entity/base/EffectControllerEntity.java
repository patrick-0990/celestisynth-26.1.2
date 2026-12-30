package org.thecelestialworkshop.celestisynth.common.entity.base;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;

public abstract class EffectControllerEntity extends Entity implements CSWeaponUtil, OwnableEntity {
   private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER_UUID = SynchedEntityData.defineId(
      EffectControllerEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE
   );
   private static final EntityDataAccessor<ItemStack> ORIGIN_ITEM = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.ITEM_STACK);
   private static final EntityDataAccessor<Float> ANGLE_X = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ANGLE_Y = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ANGLE_Z = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ANGLE_ADD_X = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ANGLE_ADD_Y = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ANGLE_ADD_Z = SynchedEntityData.defineId(EffectControllerEntity.class, EntityDataSerializers.FLOAT);
   public static final SoundEvent[] BASE_WEAPON_EFFECTS = new SoundEvent[]{
      (SoundEvent)CSSoundEvents.SWORD_SWING.get(),
      (SoundEvent)CSSoundEvents.SWORD_SWING_FIRE.get(),
      (SoundEvent)CSSoundEvents.AIR_SWING.get(),
      (SoundEvent)CSSoundEvents.SWORD_CLASH.get(),
      (SoundEvent)CSSoundEvents.FIRE_SHOOT.get(),
      (SoundEvent)CSSoundEvents.IMPACT_HIT.get()
   };
   public float damage;

   public EffectControllerEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   // Entity#hurt became final in 1.21.2; this keeps the old inherited behaviour (mark hurt, take no damage).
   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      this.markHurt();
      return false;
   }

   public void tick() {
      super.tick();
      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      if (ownerPlayer == null || ownerPlayer.isDeadOrDying()) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(OWNER_UUID, Optional.empty());
      builder.define(ORIGIN_ITEM, ItemStack.EMPTY);
      builder.define(ANGLE_X, 0.0F);
      builder.define(ANGLE_Y, 0.0F);
      builder.define(ANGLE_Z, 0.0F);
      builder.define(ANGLE_ADD_X, 0.0F);
      builder.define(ANGLE_ADD_Y, 0.0F);
      builder.define(ANGLE_ADD_Z, 0.0F);
   }

   public void readAdditionalSaveData(ValueInput compoundNBT) {
      this.remove(RemovalReason.DISCARDED);
   }

   public void addAdditionalSaveData(ValueOutput compoundNBT) {
      this.remove(RemovalReason.DISCARDED);
   }

   public int getDisappearRange() {
      return 64;
   }

   public void remove(RemovalReason pReason) {
      double range = this.getDisappearRange();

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

   public void setOwner(Player player) {
      this.setOwnerUUID(player.getUUID());
   }

   public void setOwnerUUID(@Nullable UUID ownerUuid) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerUuid).map(EntityReference::of));
   }

   @Override
   public @Nullable EntityReference<LivingEntity> getOwnerReference() {
      return this.entityData.get(OWNER_UUID).orElse(null);
   }

   @Nullable
   public UUID getOwnerUUID() {
      return this.entityData.get(OWNER_UUID).map(EntityReference::getUUID).orElse(null);
   }

   public void setOriginItem(ItemStack stack) {
      this.entityData.set(ORIGIN_ITEM, stack);
   }

   public ItemStack getOriginItem() {
      return (ItemStack)this.entityData.get(ORIGIN_ITEM);
   }

   public void setAngleX(float angleX) {
      this.entityData.set(ANGLE_X, angleX);
   }

   public float getAngleX() {
      return (Float)this.entityData.get(ANGLE_X);
   }

   public void setAngleY(float angleY) {
      this.entityData.set(ANGLE_Y, angleY);
   }

   public float getAngleY() {
      return (Float)this.entityData.get(ANGLE_Y);
   }

   public void setAngleZ(float angleZ) {
      this.entityData.set(ANGLE_Z, angleZ);
   }

   public float getAngleZ() {
      return (Float)this.entityData.get(ANGLE_Z);
   }

   public void setAddAngleX(float angleX) {
      this.entityData.set(ANGLE_ADD_X, angleX);
   }

   public float getAddAngleX() {
      return (Float)this.entityData.get(ANGLE_ADD_X);
   }

   public void setAddAngleY(float angleY) {
      this.entityData.set(ANGLE_ADD_Y, angleY);
   }

   public float getAddAngleY() {
      return (Float)this.entityData.get(ANGLE_ADD_Y);
   }

   public void setAddAngleZ(float angleZ) {
      this.entityData.set(ANGLE_ADD_Z, angleZ);
   }

   public float getAddAngleZ() {
      return (Float)this.entityData.get(ANGLE_ADD_Z);
   }
}
