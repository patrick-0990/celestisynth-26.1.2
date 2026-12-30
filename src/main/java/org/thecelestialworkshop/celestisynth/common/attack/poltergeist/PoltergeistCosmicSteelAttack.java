package org.thecelestialworkshop.celestisynth.common.attack.poltergeist;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathComputationType;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastPoltergeistWard;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class PoltergeistCosmicSteelAttack extends WeaponAttackInstance {
   public static final String IS_IMPACT_LARGE = "cs.isImpactLarge";
   public static final String QUEUE_COMBO_LARGE = "cs.queueComboLarge";
   public static final String SMASH_HEIGHT = "cs.poltergeistSmashHeight";
   public static final String SMASH_COUNT_FOR_PASSIVE = "cs.smashCountForPassive";

   public PoltergeistCosmicSteelAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_POLTERGEIST_SMASH.get();
   }

   @Override
   public int getCooldown() {
      return 200;
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.useAndDamageItem(this.getStack(), this.level, this.player, 5);
      this.getTagExtras().putBoolean("cs.queueComboLarge", false);
   }

   @Override
   public void tickAttack() {
      boolean isGiantImpact = this.getTagExtras().getBooleanOr("cs.isImpactLarge", false);
      if (this.getTimerProgress() == 5 && this.getTagExtras().getBooleanOr("cs.isImpactLarge", false)) {
         this.player.push(0.0, 1.0, 0.0);
      }

      if (this.getTimerProgress() == 18) {
         int groundY = this.getFloorPositionUnderPlayer(this.level, this.player.blockPosition()).getY();
         this.player.setDeltaMovement(0.0, groundY - this.player.getY(), 0.0);
         this.player.fallDistance = 0.0F;
      }

      if (this.getTimerProgress() == 20) {
         CSVisualType crack = isGiantImpact
            ? (CSVisualType)CSVisualTypes.POLTERGEIST_IMPACT_CRACK_LARGE.get()
            : (CSVisualType)CSVisualTypes.POLTERGEIST_IMPACT_CRACK.get();
         double range = isGiantImpact ? 6.5 : 4.0;
         double xx = this.calculateXLook(this.player) * 3.0;
         double zz = this.calculateZLook(this.player) * 3.0;
         this.player.playSound(SoundEvents.END_GATEWAY_SPAWN, 1.0F, 1.75F);
         this.player.playSound((SoundEvent)CSSoundEvents.LOUD_IMPACT.get(), 1.5F, 1.0F);
         CSEffectEntity.createInstance(this.player, null, crack, xx, isGiantImpact ? -1.3 : -0.5, zz);
         this.doImpact(isGiantImpact, xx, zz, range);
         if (isGiantImpact) {
            if (!this.level.isClientSide()) {
               SkillCastPoltergeistWard projectile = (SkillCastPoltergeistWard)((EntityType)CSEntityTypes.POLTERGEIST_WARD.get()).create(this.level, EntitySpawnReason.TRIGGERED);
               projectile.setOwnerUUID(this.player.getUUID());
               projectile.snapTo(this.player.getX() + xx, this.player.getY(), this.player.getZ() + zz);
               this.level.addFreshEntity(projectile);
            }

            this.shakeScreensForNearbyPlayers(this.player, this.level, 24.0, 60, 30, 0.035F);
         } else {
            CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.POLTERGEIST_WARD_SUMMON_SMALL.get(), xx, 1.0, zz);
            this.shakeScreensForNearbyPlayers(this.player, this.level, 12.0, 30, 15, 0.01F);
         }

         this.addComboPoint(this.getStack(), this.player);
         if (this.getTagController().getIntOr("cs.poltergeistSmashHeight", 0) > 1) {
            this.player.getCooldowns().removeCooldown(this.player.getCooldowns().getCooldownGroup(this.getStack()));
         }

         if (this.getTagExtras().getBooleanOr("cs.queueComboLarge", false)) {
            this.player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.SPEED, 80, 1));
            this.getTagExtras().putBoolean("cs.isImpactLarge", true);
            this.getTagExtras().putBoolean("cs.queueComboLarge", false);
         }
      }
   }

   public void doImpact(boolean isGiantImpact, double kbX, double kbZ, double range) {
      for (Entity entityBatch : this.iterateEntities(this.level, this.createAABB(this.player.blockPosition().offset((int)kbX, 1, (int)kbZ), range))) {
         if (entityBatch instanceof LivingEntity target && target != this.player && target.isAlive() && !this.player.isAlliedTo(target)) {
            float dmgCalc = isGiantImpact ? 1.5F : 1.2F;
            float attributedDmg = this.calculateAttributeDependentDamage(this.player, this.stack, dmgCalc);
            float smashHeightAdd = this.getTagController().getIntOr("cs.poltergeistSmashHeight", 0);
            this.initiateAbilityAttack(this.player, target, attributedDmg + smashHeightAdd, AttackHurtTypes.NO_KB);
            target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.SLOWNESS, 20, 2));
            target.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.NAUSEA, 100, 0));
            target.hurtMarked = true;
            target.setDeltaMovement(
               (target.getX() - (this.player.getX() + kbX)) / 3.0,
               (target.getY() - this.player.getY()) / 3.0,
               (target.getZ() - (this.player.getZ() + kbZ)) / 3.0
            );
            CSWeaponUtil.disableRunningWeapon(target);
            if (!this.level.isClientSide()) {
               CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setPhantomTag(this.player, 100));
            }

            if (target.isDeadOrDying()) {
               this.player.getCooldowns().removeCooldown(this.player.getCooldowns().getCooldownGroup(this.getStack()));
               this.getTagExtras().putBoolean("cs.queueComboLarge", true);
            }
         }

         if (entityBatch instanceof Projectile projectile) {
            projectile.setDeltaMovement(0.0, 1.2, 0.0);
         }
      }
   }

   @Override
   public void stopUsing() {
      this.getTagController().putInt("cs.poltergeistSmashHeight", 0);
      this.getTagExtras().putBoolean("cs.queueComboLarge", false);
   }

   @Override
   public BlockPos getFloorPositionUnderPlayer(Level level, BlockPos pos) {
      MutableBlockPos mutablePos = new MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());

      do {
         mutablePos.move(Direction.DOWN);
         this.getTagController().putInt("cs.poltergeistSmashHeight", this.getTagController().getIntOr("cs.poltergeistSmashHeight", 0) + 1);
      } while (mutablePos.getY() > level.getMinY() && level.getBlockState(mutablePos).isPathfindable(PathComputationType.LAND));

      return new BlockPos(mutablePos.getX(), mutablePos.getY(), mutablePos.getZ());
   }

   public void addComboPoint(ItemStack itemStack, Player player) {
      boolean isImpactLarge = this.attackExtras(itemStack).getBooleanOr("cs.isImpactLarge", false);
      if (!isImpactLarge && this.attackExtras(itemStack).getIntOr("cs.smashCountForPassive", 0) < 9) {
         player.playSound(SoundEvents.ENDERMAN_TELEPORT);
         this.attackExtras(itemStack).putInt("cs.smashCountForPassive", this.attackExtras(itemStack).getIntOr("cs.smashCountForPassive", 0) + 1);
      } else if (!isImpactLarge && this.attackExtras(itemStack).getIntOr("cs.smashCountForPassive", 0) >= 9) {
         player.playSound(SoundEvents.END_PORTAL_SPAWN);
         this.attackExtras(itemStack).putBoolean("cs.isImpactLarge", true);
      } else if (isImpactLarge) {
         this.attackExtras(itemStack).putBoolean("cs.isImpactLarge", false);
         this.attackExtras(itemStack).putInt("cs.smashCountForPassive", 0);
      }
   }
}
