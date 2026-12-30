package org.thecelestialworkshop.celestisynth.common.attack.cresentia;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.CrescentiaDragon;
import org.thecelestialworkshop.celestisynth.common.item.weapons.CrescentiaItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.Color;

public class CrescentiaBarrageAttack extends WeaponAttackInstance {
   public CrescentiaBarrageAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_CRESCENTIA_STRIKE.get();
   }

   @Override
   public int getCooldown() {
      return 100;
   }

   @Override
   public int getAttackStopTime() {
      return 70;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.useAndDamageItem(this.getStack(), this.level, this.player, 4);
      this.chantMessage(this.player, "crescentia", 30, Color.WHITE.argbInt());
   }

   @Override
   public void tickAttack() {
      for (CrescentiaDragon dragon : this.level
         .getEntitiesOfClass(CrescentiaDragon.class, this.player.getBoundingBox().inflate(128.0))
         .stream()
         .filter(e -> e.getOwner() == this.player)
         .toList()) {
         Vec3 opp = this.player.position().add(0.0, 1.0, 0.0).subtract(dragon.position()).normalize().scale(0.25);
         dragon.push(opp.x(), opp.y(), opp.z());
      }

      if (this.getTimerProgress() == 15) {
         this.player.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get(), 0.35F, 0.5F + this.level.getRandom().nextFloat());
         this.chantMessage(this.player, "crescentia1", 20, Color.MAGENTA.argbInt());
      }

      if (this.getTimerProgress() >= 15 && this.getTimerProgress() <= 60) {
         double range = 6.0;

         for (Entity entityBatch : this.level
            .getEntitiesOfClass(
               Entity.class,
               this.player.getBoundingBox().inflate(range, range, range).move(this.calculateXLook(this.player), 0.0, this.calculateZLook(this.player))
            )) {
            if (entityBatch instanceof LivingEntity target
               && target != this.player
               && target.isAlive()
               && !this.player.isAlliedTo(target)
               && target.distanceToSqr(this.player) <= range * range) {
               this.attributeDependentAttack(this.player, target, this.stack, 0.07F, AttackHurtTypes.RAPID);
               target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.SLOWNESS, 20, 2));
            }

            if (entityBatch instanceof Projectile projectile) {
               CrescentiaItem.createCrescentiaFirework(this.getStack(), this.level, this.player, projectile.getX(), projectile.getY(), projectile.getZ(), true);
               this.player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.0F, 1.0F);
               projectile.remove(RemovalReason.DISCARDED);
            }
         }

         if (this.getTimerProgress() % 30 == 0) {
            this.player.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get(), 0.15F, 1.0F + (float)(this.player.getRandom().nextGaussian() * 0.25));
         }

         if (this.getTimerProgress() % 5 == 0) {
            if (this.level.getRandom().nextBoolean()) {
               CSEffectEntity.createInstance(
                  this.player,
                  null,
                  (CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE.get(),
                  this.calculateXLook(this.player),
                  -0.3,
                  this.calculateZLook(this.player)
               );
            } else {
               CSEffectEntity.createInstance(
                  this.player,
                  null,
                  (CSVisualType)CSVisualTypes.CRESCENTIA_STRIKE_INVERTED.get(),
                  this.calculateXLook(this.player),
                  -0.3,
                  this.calculateZLook(this.player)
               );
            }

            playRandomBladeSound(this.player, BASE_WEAPON_EFFECTS.length);
         }

         if (this.getTimerProgress() % 2 == 0) {
            CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.SOLARIS_AIR_LARGE.get(), 0.0, -1.0, 0.0);
            float offX = this.level.getRandom().nextFloat() * 16.0F - 8.0F;
            float offY = this.level.getRandom().nextFloat() * 16.0F - 8.0F;
            float offZ = this.level.getRandom().nextFloat() * 16.0F - 8.0F;
            CrescentiaItem.createCrescentiaFirework(
               this.getStack(), this.level, this.player, this.player.getX() + offX, this.player.getY() + offY, this.player.getZ() + offZ, false
            );
            if (this.level.getRandom().nextBoolean()) {
               CrescentiaItem.createCrescentiaFirework(
                  this.getStack(), this.level, this.player, this.player.getX() + offZ, this.player.getY() + offX, this.player.getZ() + offY, false
               );
            }
         }
      }
   }

   @Override
   public void stopUsing() {
   }
}
