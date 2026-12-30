package org.thecelestialworkshop.celestisynth.common.entity.base;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class CSEffectEntity extends Entity implements GeoEntity {
   private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER_UUID = SynchedEntityData.defineId(
      CSEffectEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE
   );
   private static final EntityDataAccessor<String> VISUAL_ID = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<String> ANIMATION_ID = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> FRAME_LEVEL = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SET_ROT_X = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SET_ROT_Z = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> CUSTOMIZABLE_SIZE = SynchedEntityData.defineId(CSEffectEntity.class, EntityDataSerializers.FLOAT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final RawAnimation DEFAULT_ANIMATION = RawAnimation.begin().thenLoop("animation.cs_effect.spin");
   private Entity toFollow;
   private int lifespan;
   private int frameTimer;

   public CSEffectEntity(EntityType<? extends CSEffectEntity> type, Level level) {
      super(type, level);
      // Frustum culling is disabled in the renderer (affectedByCulling), see 1.21.2 changes.
   }

   @Nullable
   public static CSEffectEntity getEffectInstance(
      LivingEntity owner, @Nullable Entity toFollow, CSVisualType visual, double offsetX, double offsetY, double offsetZ
   ) {
      if (owner == null) {
         return null;
      }

      CSEffectEntity slash = (CSEffectEntity)((EntityType)CSEntityTypes.CS_EFFECT.get()).create(owner.level(), EntitySpawnReason.TRIGGERED);
      slash.setVisualID(visual.getName());
      slash.setAnimationID(visual.getAnimation().getAnimName());
      if (toFollow != null) {
         slash.snapTo(toFollow.getX() + offsetX, toFollow.getY() - 1.5 + offsetY, toFollow.getZ() + offsetZ);
      } else {
         slash.snapTo(owner.getX() + offsetX, owner.getY() - 1.5 + offsetY, owner.getZ() + offsetZ);
      }

      slash.setOwnerUuid(owner.getUUID());
      slash.setToFollow(toFollow);
      slash.setRandomRotation();
      slash.setXRot(owner.getXRot());
      slash.xRotO = slash.getXRot();
      slash.setYRot(owner.getYRot());
      slash.yRotO = slash.getYRot();
      slash.setRot(slash.getYRot(), slash.getXRot());
      return slash;
   }

   public void setRandomRotation() {
      int rotationX = this.random.nextInt(360);
      int rotationZ = this.random.nextInt(360);
      this.setRotationX(rotationX);
      this.setRotationZ(rotationZ);
   }

   public static void createInstance(LivingEntity owner, @Nullable Entity toFollow, CSVisualType effectTypes) {
      createInstance(owner, toFollow, effectTypes, 0.0, 0.0, 0.0);
   }

   public static void createInstanceLockedPos(LivingEntity owner, @Nullable Entity toFollow, CSVisualType effectTypes, double x, double y, double z) {
      if (owner != null) {
         CSEffectEntity slash = getEffectInstance(owner, toFollow, effectTypes, x, y, z);
         slash.snapTo(x, y, z);
         owner.level().addFreshEntity(slash);
      }
   }

   public static void createInstance(LivingEntity owner, @Nullable Entity toFollow, CSVisualType effectTypes, double xOffset, double yOffset, double zOffset) {
      if (owner != null) {
         CSEffectEntity slash = getEffectInstance(owner, toFollow, effectTypes, xOffset, yOffset, zOffset);
         slash.setOwnerUuid(owner.getUUID());
         slash.setToFollow(toFollow);
         owner.level().addFreshEntity(slash);
      }
   }

   public boolean isControlledByLocalInstance() {
      return true;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(
         new AnimationController<>(state -> this.getAnimationID() != null && this.getVisualType().getAnimation() != null
               ? state.setAndContinue(RawAnimation.begin().thenLoop(this.getAnimationID()))
               : state.setAndContinue(DEFAULT_ANIMATION)
         )
      );
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public CSVisualType getVisualType() {
      if (this.getVisualID() != null && !this.getVisualID().equals("none")) {
         for (DeferredHolder<CSVisualType, ? extends CSVisualType> visual : CSVisualTypes.VISUALS.getEntries()) {
            if (this.getVisualID().equals(((CSVisualType)visual.get()).getName())) {
               return (CSVisualType)visual.get();
            }
         }
      }

      return this.getDefaultVisual();
   }

   public void setVisualType(CSVisualType getEffectType) {
      this.setVisualID(getEffectType.getName());
   }

   public String getVisualID() {
      return (String)this.entityData.get(VISUAL_ID);
   }

   public void setVisualID(String value) {
      this.entityData.set(VISUAL_ID, value);
   }

   public String getAnimationID() {
      return (String)this.entityData.get(ANIMATION_ID);
   }

   public void setAnimationID(String value) {
      this.entityData.set(ANIMATION_ID, value);
   }

   public int getFrameLevel() {
      return (Integer)this.entityData.get(FRAME_LEVEL);
   }

   public void setFrameLevel(int value) {
      this.entityData.set(FRAME_LEVEL, value);
   }

   public void setRotationX(int rotationX) {
      this.entityData.set(SET_ROT_X, rotationX);
   }

   public void setRotationZ(int rotationZ) {
      this.entityData.set(SET_ROT_Z, rotationZ);
   }

   public int getRotationX() {
      return (Integer)this.entityData.get(SET_ROT_X);
   }

   public int getRotationZ() {
      return (Integer)this.entityData.get(SET_ROT_Z);
   }

   public float getCustomizableSize() {
      return (Float)this.entityData.get(CUSTOMIZABLE_SIZE);
   }

   public void setCustomizableSize(float size) {
      this.entityData.set(CUSTOMIZABLE_SIZE, size);
   }

   public void setOwnerUuid(@Nullable UUID ownerUuid) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerUuid).map(EntityReference::of));
   }

   @Nullable
   public UUID getOwnerUuid() {
      return this.entityData.get(OWNER_UUID).map(EntityReference::getUUID).orElse(null);
   }

   public Entity getToFollow() {
      return this.toFollow;
   }

   public void setToFollow(Entity livingEntity) {
      this.toFollow = livingEntity;
   }

   public void setLifespan(int value) {
      this.lifespan = value;
   }

   // Entity#hurt became final in 1.21.2; this keeps the old inherited behaviour (mark hurt, take no damage).
   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      this.markHurt();
      return false;
   }

   public void tick() {
      if (this.getOwnerUuid() == null) {
         this.remove(RemovalReason.DISCARDED);
         Celestisynth.LOGGER.debug("Removed CSEffect with no owner!");
      }

      this.frameTimer++;
      if (this.frameTimer >= this.getVisualType().getFramesSpeed()) {
         this.setFrameLevel(this.getFrameLevel() == this.getVisualType().getFrames() ? 1 : this.getFrameLevel() + 1);
         this.frameTimer = 0;
      }

      if (this.toFollow != null) {
         if (this.getVisualType() == CSVisualTypes.AQUAFLORA_FLOWER_BIND.get()) {
            this.calculateCustomizableSize((float)(this.toFollow.getBbWidth() - this.toFollow.getBbWidth() / 4.5), -this.getCustomizableSize());
         } else {
            this.snapTo(this.toFollow.getX(), this.getY(), this.toFollow.getZ());
         }
      }

      this.lifespan++;
      if (this.lifespan >= this.getVisualType().getAnimation().getLifespan()) {
         this.setLifespan(0);
         this.remove(RemovalReason.DISCARDED);
      }

      super.tick();
   }

   public void calculateCustomizableSize(float size, double yOff) {
      this.setYRot(this.toFollow.getYRot());
      this.yRotO = this.getYRot();
      this.setRot(this.getYRot(), this.getXRot());
      this.setCustomizableSize(size);
      this.snapTo(this.toFollow.getX(), this.toFollow.getY() + yOff, this.toFollow.getZ());
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(OWNER_UUID, Optional.empty());
      builder.define(VISUAL_ID, "none");
      builder.define(ANIMATION_ID, "none");
      builder.define(FRAME_LEVEL, 1);
      builder.define(SET_ROT_X, 0);
      builder.define(SET_ROT_Z, 0);
      builder.define(CUSTOMIZABLE_SIZE, 1.0F);
   }

   public void readAdditionalSaveData(ValueInput compoundNBT) {
      this.remove(RemovalReason.DISCARDED);
   }

   public void addAdditionalSaveData(ValueOutput compoundNBT) {
      this.remove(RemovalReason.DISCARDED);
   }

   public CSVisualType getDefaultVisual() {
      return (CSVisualType)CSVisualTypes.SOLARIS_BLITZ.get();
   }
}
