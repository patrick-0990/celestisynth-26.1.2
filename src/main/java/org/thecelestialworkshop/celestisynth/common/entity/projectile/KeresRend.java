package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.registry.CSDamageSources;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class KeresRend extends ThrowableProjectile implements GeoEntity, CSWeaponUtil {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final List<LivingEntity> finishedAttacking = new ArrayList();
   public float baseDamage = 2.0F;

   public KeresRend(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public KeresRend(EntityType<? extends ThrowableProjectile> pEntityType, double pX, double pY, double pZ, Level pLevel) {
      super(pEntityType, pX, pY, pZ, pLevel);
   }

   public KeresRend(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
   }

   public void tick() {
      super.tick();
      if (this.getOwner() == null) {
         this.remove(RemovalReason.DISCARDED);
      }

      this.setDeltaMovement(this.getDeltaMovement().scale(1.1));
      AABB movedBB = this.getBoundingBox().inflate(0.0, 16.0, 0.0).move(0.0, 12.0, 0.0);

      for (double i = 0.0; i <= 12.0; i += 4.0) {
         this.checkWalls(movedBB.move(this.getDeltaMovement().normalize().scale(i)));
      }

      this.shakeScreensForNearbyPlayers(this, this.level(), 128.0, 40, 30, 0.04F);

      for (int i = 0; i < 22.5; i++) {
         Vec3 particleDir = Vec3.ZERO.add(Mth.sin(i), Mth.cos(i), 0.0).scale(1.4);
         Vec3 rotated = particleDir.xRot(this.getXRot() * (float) (Math.PI / 180.0)).yRot(this.getYRot() * (float) (Math.PI / 180.0));
         ParticleUtil.sendParticle(
            this.level(), (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(), this.position().add(0.0, 3.0, 0.0).add(this.getLookAngle().scale(2.0)), rotated
         );
      }

      Vec3 deltaBase = this.getDeltaMovement().normalize();

      for (double i = 0.0; i <= 22.5; i++) {
         Vec3 rotRight = deltaBase.scale(this.random.nextGaussian() * 0.75).yRot(90.0F);
         ParticleUtil.sendParticle(
            this.level(), ParticleTypes.POOF, this.getX(), this.getY() + 4.0, this.getZ(), rotRight.x(), this.random.nextGaussian() * 0.75, rotRight.z()
         );
         Vec3 rotLeft = deltaBase.scale(this.random.nextGaussian() * 0.75).yRot(-90.0F);
         ParticleUtil.sendParticle(
            this.level(), ParticleTypes.POOF, this.getX(), this.getY() + 4.0, this.getZ(), rotLeft.x(), this.random.nextGaussian() * 0.75, rotLeft.z()
         );
      }

      if (this.tickCount >= 30) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.keres_rend.idle"))));
   }

   private void checkWalls(AABB pArea) {
      if (this.level() instanceof ServerLevel serverLevel
         && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)
         && (Boolean)CSConfigManager.COMMON.keresCarnageIncarnateGriefing.get()) {
         double iter = 0.0;
         int minY = Mth.floor(pArea.minY);
         int maxY = Mth.floor(pArea.maxY);

         for (int yy = minY; yy <= maxY; yy++) {
            iter += 0.25;
            pArea = pArea.inflate(iter / 6.0);
            int minX = Mth.floor(pArea.minX);
            int maxX = Mth.floor(pArea.maxX);
            int minZ = Mth.floor(pArea.minZ);
            int maxZ = Mth.floor(pArea.maxZ);

            for (int xx = minX; xx <= maxX; xx++) {
               for (int zz = minZ; zz <= maxZ; zz++) {
                  BlockPos blockpos = new BlockPos(xx, yy, zz);
                  BlockState blockstate = this.level().getBlockState(blockpos);
                  if (!blockstate.isAir()
                     && !blockstate.liquid()
                     && !blockstate.is(BlockTags.DRAGON_IMMUNE)
                     && (blockpos.getX() != this.getOwner().getBlockX() || blockpos.getZ() != this.getOwner().getBlockZ())) {
                     if (!this.level().isClientSide()) {
                        if (yy == minY) {
                           this.level().setBlock(blockpos, Fluids.LAVA.defaultFluidState().createLegacyBlock(), 2);
                        } else {
                           this.level().setBlockAndUpdate(blockpos, Blocks.AIR.defaultBlockState());
                        }
                     }

                     double xR = this.random.nextGaussian() * 0.5;
                     double yR = this.random.nextGaussian() * 0.5;
                     double zR = this.random.nextGaussian() * 0.5;
                     ParticleUtil.sendParticle(this.level(), ParticleTypes.FLASH, xx + xR, yy + yR, zz + zR);
                  }
               }
            }
         }
      }

      this.playSound(SoundEvents.BLAZE_SHOOT, 0.1F, 1.0F);

      for (LivingEntity target : this.level()
         .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 4.0, 4.0))
         .stream()
         .filter(living -> living != this.getOwner() && !this.finishedAttacking.contains(living))
         .toList()) {
         if (this.getOwner() instanceof LivingEntity owner) {
            target.addEffect(new MobEffectInstance(CSMobEffects.CURSEBANE, 250, 7));
            float damageCalculation = this.baseDamage + target.getMaxHealth() * (this.baseDamage * 0.015F);
            owner.heal(damageCalculation / 8.0F);
            if (owner instanceof Player player) {
               player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + (int)(damageCalculation * 0.025));
               player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + (int)(damageCalculation * 0.025));
            }

            this.initiateAbilityAttack(owner, target, damageCalculation, CSDamageSources.instance(this.level()).erasure(owner), AttackHurtTypes.RAPID_NO_KB);
            if (target.isDeadOrDying()) {
               target.remove(RemovalReason.KILLED);
            }

            this.finishedAttacking.add(target);
         }
      }
   }

   protected void readAdditionalSaveData(ValueInput pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.remove(RemovalReason.DISCARDED);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean isInWater() {
      return false;
   }

   public boolean isNoGravity() {
      return true;
   }

   protected void defineSynchedData(Builder builder) {
   }
}
