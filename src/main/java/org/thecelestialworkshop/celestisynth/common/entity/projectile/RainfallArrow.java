package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.thecelestialworkshop.celestisynth.util.SerializationUtil;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastRainfallRain;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class RainfallArrow extends AbstractArrow implements CSWeaponUtil {
   private static final EntityDataAccessor<Boolean> IS_STRONG = SynchedEntityData.defineId(RainfallArrow.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_FLAMING = SynchedEntityData.defineId(RainfallArrow.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Vector3fc> ORIGIN = SynchedEntityData.defineId(RainfallArrow.class, EntityDataSerializers.VECTOR3);
   private static final EntityDataAccessor<Boolean> SHOULD_IMBUE_QUASAR = SynchedEntityData.defineId(RainfallArrow.class, EntityDataSerializers.BOOLEAN);
   private final RainfallSerenityItem rawRainfallItem = (RainfallSerenityItem)CSItems.RAINFALL_SERENITY.get();
   public boolean isMultishot = false;
   public RainfallTurret turretSource = null;

   public RainfallArrow(EntityType<? extends RainfallArrow> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public RainfallArrow(Level pLevel, double pX, double pY, double pZ) {
      super((EntityType)CSEntityTypes.RAINFALL_ARROW.get(), pX, pY, pZ, pLevel, new ItemStack(Items.ARROW), null);
   }

   public RainfallArrow(Level pLevel, LivingEntity pShooter) {
      super((EntityType)CSEntityTypes.RAINFALL_ARROW.get(), pShooter, pLevel, new ItemStack(Items.ARROW), null);
   }

   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.ARROW);
   }

   public RainfallArrow(AbstractArrow arrow) {
      this(arrow.level(), (LivingEntity)arrow.getOwner());
   }

   /**
    * Reads the additional save data of another arrow (Multishot clones copy the original arrow). Entity save hooks
    * are protected since 1.21.5, so the copy goes through this method.
    */
   public double getBaseDamage() {
      return this.baseDamage;
   }

   public void readAdditionalSaveDataFrom(CompoundTag tag) {
      this.readAdditionalSaveData(SerializationUtil.input(this.registryAccess(), tag));
   }

   public void tick() {
      super.tick();
      if (this.tickCount > 5) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
      super.shoot(pX, pY, pZ, pVelocity, pInaccuracy);
      this.setDeltaMovement(this.getDeltaMovement().scale(30.0));
   }

   public boolean isNoGravity() {
      return true;
   }

   public void hitEffect(HitResult pResult, BlockPos hitPos) {
      if (this.isStrong()) {
         if (pResult instanceof BlockHitResult || pResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity) {
            for (Entity potentialTarget : this.rawRainfallItem.iterateEntities(this.level(), this.rawRainfallItem.createAABB(hitPos, 4.0))) {
               if (potentialTarget instanceof LivingEntity target && potentialTarget != this.getOwner()) {
                  if (this.isFlaming()) {
                     target.igniteForSeconds(2.0F);
                  }

                  target.hurt(this.damageSources().indirectMagic(this, this.getOwner() != null ? this.getOwner() : null), 2.0F);
                  target.invulnerableTime = 0;
               }
            }
         }

         if (pResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity target) {
            this.setPierceLevel((byte)(this.getPierceLevel() + 1));
            if (this.turretSource != null) {
               target.setLastHurtByMob(this.turretSource);
            }

            CSEntityCapabilityProvider.get(target).ifPresent(data -> {
               if (this.getOwner() instanceof LivingEntity player && data.getQuasarImbueSource() == player) {
                  SkillCastRainfallRain projectile = (SkillCastRainfallRain)((EntityType)CSEntityTypes.RAINFALL_RAIN.get()).create(player.level(), EntitySpawnReason.TRIGGERED);
                  projectile.targetPos = new BlockPos(ehr.getEntity().blockPosition());
                  projectile.setOwnerUUID(player.getUUID());
                  projectile.snapTo(ehr.getEntity().getX(), ehr.getEntity().getY() + 15.0, ehr.getEntity().getZ());
                  projectile.baseDamage = this.getBaseDamage() * 0.25;
                  projectile.isMultishot = this.isMultishot;
                  player.level().addFreshEntity(projectile);
               }
            });
            if (this.random.nextInt(3) == 1) {
               for (Entity imbueSource : this.rawRainfallItem.iterateEntities(this.level(), this.rawRainfallItem.createAABB(hitPos, 24.0))) {
                  if (imbueSource instanceof LivingEntity livingSource) {
                     CSEntityCapabilityProvider.get(livingSource)
                        .ifPresent(
                           data -> {
                              if (imbueSource != ehr.getEntity() && this.getOwner() instanceof Player player && data.getQuasarImbueSource() == player) {
                                 ehr.getEntity().invulnerableTime = 0;
                                 if (!this.level().isClientSide()) {
                                    RainfallArrow rainfallArrow = new RainfallArrow(this.level(), player);
                                    rainfallArrow.setOwner(player);
                                    rainfallArrow.snapTo(imbueSource.position());
                                    rainfallArrow.pickup = Pickup.CREATIVE_ONLY;
                                    rainfallArrow.setOrigin(imbueSource.getEyePosition());
                                    rainfallArrow.setPierceLevel((byte)3);
                                    rainfallArrow.setBaseDamage(this.getBaseDamage() * 0.35);
                                    rainfallArrow.setImbueQuasar(false);
                                    double offsetHitResultY = ehr.getEntity().getY() + 1.5;
                                    double finalDistX = ehr.getEntity().getX() - imbueSource.getX();
                                    double offsetDistY = offsetHitResultY - imbueSource.getY() + 1.5;
                                    double finalDistZ = ehr.getEntity().getZ() - imbueSource.getZ();
                                    rainfallArrow.shoot(finalDistX, offsetDistY, finalDistZ, 3.0F, 0.0F);
                                    this.level().addFreshEntity(rainfallArrow);
                                 }

                                 this.level()
                                    .playSound(
                                       null,
                                       player.getX(),
                                       player.getY(),
                                       player.getZ(),
                                       (SoundEvent)CSSoundEvents.LASER_SHOOT.get(),
                                       SoundSource.PLAYERS,
                                       0.7F,
                                       2.0F
                                    );
                                 data.clearQuasarImbue();
                              }
                           }
                        );
                  }
               }
            }

            if (ehr.getEntity() instanceof LivingEntity lt) {
               CSEntityCapabilityProvider.get(lt).ifPresent(data -> {
                  if (this.isImbueQuasar() && this.getOwner() instanceof LivingEntity living) {
                     data.setQuasarImbue(living, 200);
                  }
               });
            }
         }
      }

      this.playSound(SoundEvents.ENDER_EYE_DEATH, 1.0F, 1.0F + this.random.nextFloat());
      int amount = 60;

      for (int e = 0; e < amount; e++) {
         ParticleUtil.sendParticle(
            this.level(),
            (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
            Vec3.atCenterOf(hitPos),
            Vec3.ZERO.add(this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2)
         );
      }
   }

   public void remove(RemovalReason pReason) {
      super.remove(pReason);
   }

   public void markForLaser() {
   }

   protected void onHitBlock(BlockHitResult pResult) {
      super.onHitBlock(pResult);
      if (this.level().getBlockState(pResult.getBlockPos()).isCollisionShapeFullBlock(this.level(), pResult.getBlockPos())) {
         this.hitEffect(pResult, pResult.getBlockPos());
      }

      this.remove(RemovalReason.DISCARDED);
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (pResult.getEntity() instanceof RainfallTurret turret) {
         if (turret.getOwner() != this.getOwner()) {
            this.hitEffect(pResult, pResult.getEntity().blockPosition());
         }
      } else {
         this.hitEffect(pResult, pResult.getEntity().blockPosition());
      }

      pResult.getEntity().invulnerableTime = 0;
   }

   public boolean hurtServer(ServerLevel hurtLevel, DamageSource pSource, float pAmount) {
      return false;
   }

   public boolean isInvulnerable() {
      return true;
   }

   protected ItemStack getPickupItem() {
      return ItemStack.EMPTY;
   }

   protected float getWaterInertia() {
      return 1.0F;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(IS_STRONG, false);
      builder.define(IS_FLAMING, false);
      builder.define(ORIGIN, new Vector3f(0.0F, 0.0F, 0.0F));
      builder.define(SHOULD_IMBUE_QUASAR, true);
   }

   public boolean isStrong() {
      return (Boolean)this.entityData.get(IS_STRONG);
   }

   public void setStrong(boolean isStrong) {
      this.entityData.set(IS_STRONG, isStrong);
   }

   public boolean isFlaming() {
      return (Boolean)this.entityData.get(IS_FLAMING);
   }

   public void setFlaming(boolean isFlaming) {
      this.entityData.set(IS_FLAMING, isFlaming);
   }

   public Vec3 getOrigin() {
      return new Vec3(this.entityData.get(ORIGIN));
   }

   public void setOrigin(Vec3 origin) {
      this.entityData.set(ORIGIN, origin.toVector3f());
   }

   public boolean isImbueQuasar() {
      return (Boolean)this.entityData.get(SHOULD_IMBUE_QUASAR);
   }

   public void setImbueQuasar(boolean imbueAllow) {
      this.entityData.set(SHOULD_IMBUE_QUASAR, imbueAllow);
   }
}
