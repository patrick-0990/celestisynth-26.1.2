package org.thecelestialworkshop.celestisynth.common.entity.base;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SummonableEntity extends Mob implements OwnableEntity {
   private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER_UUID = SynchedEntityData.defineId(
      SummonableEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE
   );

   protected SummonableEntity(EntityType<? extends Mob> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public void setOwner(Player player) {
      this.setOwnerUUID(player.getUUID());
   }

   public boolean isOwnedBy(LivingEntity pEntity) {
      return pEntity == this.getOwner();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER_UUID, Optional.empty());
   }

   public void addAdditionalSaveData(ValueOutput pCompound) {
      super.addAdditionalSaveData(pCompound);
      EntityReference.store(this.getOwnerReference(), pCompound, "Owner");
   }

   public void readAdditionalSaveData(ValueInput pCompound) {
      super.readAdditionalSaveData(pCompound);
      EntityReference<LivingEntity> owner = EntityReference.readWithOldOwnerConversion(pCompound, "Owner", this.level());
      this.entityData.set(OWNER_UUID, Optional.ofNullable(owner));
   }

   // Entity#isAlliedTo(Entity) is final since 1.21.5; this hook is what it asks both entities.
   @Override
   protected boolean considersEntityAsAlly(Entity pEntity) {
      if (this.getOwner() != null) {
         LivingEntity livingentity = this.getOwner();
         if (pEntity == livingentity) {
            return true;
         }

         if (livingentity != null) {
            return livingentity.isAlliedTo(pEntity);
         }
      }

      return super.considersEntityAsAlly(pEntity);
   }

   @Override
   public @Nullable EntityReference<LivingEntity> getOwnerReference() {
      return this.entityData.get(OWNER_UUID).orElse(null);
   }

   @Nullable
   public UUID getOwnerUUID() {
      EntityReference<LivingEntity> owner = this.getOwnerReference();
      return owner != null ? owner.getUUID() : null;
   }

   public void setOwnerUUID(@Nullable UUID pUuid) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid).map(EntityReference::of));
   }
}
