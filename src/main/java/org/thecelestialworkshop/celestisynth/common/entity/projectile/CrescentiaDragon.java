package org.thecelestialworkshop.celestisynth.common.entity.projectile;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.item.weapons.CrescentiaItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class CrescentiaDragon extends ThrowableProjectile implements GeoEntity, CSWeaponUtil {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public LivingEntity chomped;
   public float damage = 2.0F;
   public int lifespan = 100;

   public CrescentiaDragon(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public CrescentiaDragon(EntityType<? extends ThrowableProjectile> pEntityType, double pX, double pY, double pZ, Level pLevel) {
      super(pEntityType, pX, pY, pZ, pLevel);
   }

   public CrescentiaDragon(EntityType<? extends ThrowableProjectile> pEntityType, LivingEntity pShooter, Level pLevel) {
      // 1.21.1 ThrowableProjectile(type, shooter, level): spawn at the shooter's eyes and set the owner.
      super(pEntityType, pShooter.getX(), pShooter.getEyeY() - 0.1F, pShooter.getZ(), pLevel);
      this.setOwner(pShooter);
      // Frustum culling is disabled in the renderer (affectedByCulling), see 1.21.2 changes.
   }

   public void tick() {
      super.tick();
      Vec3 offsetVector = this.getDeltaMovement().normalize().scale(6.0);

      for (int i = 0; i < 15; i++) {
         double xx = this.random.nextGaussian() * 0.15F;
         double yy = this.random.nextGaussian() * 0.15F;
         double zz = this.random.nextGaussian() * 0.15F;
         Vec3 direction = this.position();
         ParticleUtil.sendParticle(
            this.level(),
            ParticleTypes.END_ROD,
            direction.x() + offsetVector.x(),
            direction.y() + offsetVector.y() + 0.5,
            direction.z() + offsetVector.z(),
            xx,
            yy,
            zz
         );
      }

      List<Entity> entities = this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(4.0));
      ItemStack fireworkStack = new ItemStack(Items.FIREWORK_ROCKET);
      if (this.getOwner() instanceof Player playerOwner) {
         List<LivingEntity> entitiesFiltered = entities.stream()
            .filter(ent -> ent instanceof LivingEntity && ent != playerOwner)
            .map(LivingEntity.class::cast)
            .toList();
         if (this.chomped == null && !entitiesFiltered.isEmpty()) {
            this.chomped = (LivingEntity)entitiesFiltered.get(this.random.nextInt(entitiesFiltered.size()));
         }

         for (Entity entityBatch : entities) {
            if (entityBatch instanceof LivingEntity target && target != this.getOwner() && target.isAlive()) {
               this.initiateAbilityAttack(playerOwner, target, this.damage, AttackHurtTypes.RAPID_NO_KB);
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.SLOWNESS, 20, 2));
            }

            if (entityBatch instanceof Projectile projectile && projectile.getOwner() != this.getOwner()) {
               CrescentiaItem.createCrescentiaFirework(fireworkStack, this.level(), playerOwner, projectile.getX(), projectile.getY(), projectile.getZ(), true);
               projectile.remove(RemovalReason.DISCARDED);
            }
         }

         if (this.chomped != null) {
            Vec3 vector = this.position().add(0.0, -1.0, 0.0).add(offsetVector).subtract(this.chomped.position());
            this.chomped.setDeltaMovement(vector.x(), vector.y(), vector.z());
            this.lifespan = this.lifespan - (int)this.chomped.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 2;
         }

         if (this.tickCount % 5 == 0) {
            if (this.random.nextBoolean()) {
               CSEffectEntity.createInstance(playerOwner, this, (CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE.get(), 0.0, -1.5, 0.0);
            } else {
               CSEffectEntity.createInstance(playerOwner, this, (CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE_INVERTED.get(), 0.0, -1.5, 0.0);
            }
         }

         if (this.tickCount % 30 == 0) {
            this.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get(), 0.2F, 0.5F + (float)(this.random.nextGaussian() * 0.25));
         }

         CSEffectEntity.createInstance(playerOwner, this, (CSVisualType)CSVisualTypes.SOLARIS_AIR.get());
         if (this.tickCount % 10 == 0) {
            float offX = this.random.nextFloat() * 20.0F - 10.0F;
            float offY = this.random.nextFloat() * 20.0F - 10.0F;
            float offZ = this.random.nextFloat() * 20.0F - 10.0F;
            CrescentiaItem.createCrescentiaFirework(fireworkStack, this.level(), playerOwner, this.getX() + offX, this.getY() + offY, this.getZ() + offZ, false);
         }
      }

      if (this.tickCount > this.lifespan) {
         this.level().explode(this.getOwner(), this.getX(), this.getY(), this.getZ(), 1.0F, ExplosionInteraction.MOB);
         this.remove(RemovalReason.DISCARDED);
      }
   }

   protected void onHitBlock(BlockHitResult pResult) {
      super.onHitBlock(pResult);
      this.level().explode(this.getOwner(), this.getX(), this.getY(), this.getZ(), 1.0F, ExplosionInteraction.MOB);
      this.remove(RemovalReason.DISCARDED);
   }

   protected void onHitEntity(EntityHitResult pResult) {
      super.onHitEntity(pResult);
      if (pResult.getEntity() instanceof LivingEntity target && pResult.getEntity() != this.getOwner()) {
         this.chomped = target;
      }
   }

   public boolean isNoGravity() {
      return true;
   }

   public boolean isControlledByLocalInstance() {
      return true;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.crescentia_dragon.idle"))));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   protected void defineSynchedData(Builder builder) {
   }
}
