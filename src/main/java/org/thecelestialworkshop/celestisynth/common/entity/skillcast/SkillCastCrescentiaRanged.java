package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.item.weapons.CrescentiaItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class SkillCastCrescentiaRanged extends EffectControllerEntity {
   public SkillCastCrescentiaRanged(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      this.setAngleX(this.getAngleX() + this.getAddAngleX());
      this.setAngleY(this.getAngleY() + this.getAddAngleY());
      this.setAngleZ(this.getAngleZ() + this.getAddAngleZ());
      double newX = this.getX() + this.getAngleX();
      double newY = this.getY() + this.getAngleY();
      double newZ = this.getZ() + this.getAngleZ();
      BlockPos newPos = new BlockPos((int)newX, (int)newY, (int)newZ);
      double range = 7.0;
      List<Entity> entities = this.level()
         .getEntitiesOfClass(Entity.class, new AABB(newX + range, newY + range, newZ + range, newX - range, newY - range, newZ - range));
      ItemStack fireworkStack = new ItemStack(Items.FIREWORK_ROCKET);

      for (Entity entityBatch : entities) {
         if (entityBatch instanceof LivingEntity target && target != ownerPlayer && target.isAlive()) {
            this.initiateAbilityAttack(ownerPlayer, target, 0.45F, AttackHurtTypes.RAPID_NO_KB);
            target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
         }

         if (entityBatch instanceof Projectile projectile) {
            CrescentiaItem.createCrescentiaFirework(fireworkStack, this.level(), ownerPlayer, projectile.getX(), projectile.getY(), projectile.getZ(), true);
            projectile.remove(RemovalReason.DISCARDED);
         }
      }

      if (this.tickCount % 3 == 0) {
         float offX = this.random.nextFloat() * 20.0F - 10.0F;
         float offY = this.random.nextFloat() * 20.0F - 10.0F;
         float offZ = this.random.nextFloat() * 20.0F - 10.0F;
         CrescentiaItem.createCrescentiaFirework(
            fireworkStack,
            this.level(),
            ownerPlayer,
            this.getX() + this.getAngleX() + offX,
            this.getY() + this.getAngleY() + offY,
            this.getZ() + this.getAngleZ() + offZ,
            false
         );
         CrescentiaItem.createCrescentiaFirework(
            fireworkStack, this.level(), ownerPlayer, this.getAngleX() + offZ, this.getAngleY() - 1.5 + offX, this.getAngleZ() + offY, false
         );
      }

      if (this.random.nextBoolean()) {
         CSEffectEntity.createInstance(
            ownerPlayer, this, (CSVisualType)CSVisualTypes.CRESCENTIA_THROW.get(), this.getAngleX(), this.getAngleY() - 1.5, this.getAngleZ()
         );
      } else {
         CSEffectEntity.createInstance(
            ownerPlayer, this, (CSVisualType)CSVisualTypes.CRESCENTIA_THROW_INVERTED.get(), this.getAngleX(), this.getAngleY() - 1.5, this.getAngleZ()
         );
      }

      CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.SOLARIS_AIR.get(), this.getAngleX(), this.getAngleY(), this.getAngleZ());
      this.playRandomBladeSound(BASE_WEAPON_EFFECTS.length, newX, newY, newZ);
      int radius = 2;

      for (int sx = -radius; sx <= radius; sx++) {
         for (int sy = -radius; sy <= radius; sy++) {
            for (int sz = -radius; sz <= radius; sz++) {
               if (this.level().getBlockState(newPos.offset(sx, sy, sz)).canBeReplaced()) {
                  this.level().destroyBlock(newPos.offset(sx, sy, sz), false, ownerPlayer);
               }
            }
         }
      }

      if (this.tickCount == 100 || !this.level().getBlockState(newPos).isAir()) {
         this.level().explode(ownerPlayer, newX, newY, newZ, 3.0F, ExplosionInteraction.TNT);
         CrescentiaItem.createCrescentiaFirework(fireworkStack, this.level(), ownerPlayer, newX, newY, newZ, true);
         this.remove(RemovalReason.DISCARDED);
      }
   }

   public void playRandomBladeSound(int length, double x, double y, double z) {
      SoundEvent randomSound = BASE_WEAPON_EFFECTS[this.random.nextInt(length)];
      this.level()
         .playSound(this.level().getPlayerByUUID(this.getOwnerUUID()), x, y, z, randomSound, SoundSource.HOSTILE, 0.1F, 0.5F + new Random().nextFloat());
   }
}
