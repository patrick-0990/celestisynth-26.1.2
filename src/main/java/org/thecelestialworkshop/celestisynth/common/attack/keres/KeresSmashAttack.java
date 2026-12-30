package org.thecelestialworkshop.celestisynth.common.attack.keres;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastKeresSmash;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class KeresSmashAttack extends WeaponAttackInstance {
   public KeresSmashAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_SMASH.get();
   }

   @Override
   public boolean sameAnimationForBothHands() {
      return true;
   }

   @Override
   public int getCooldown() {
      return 100;
   }

   @Override
   public int getAttackStopTime() {
      return 100;
   }

   @Override
   public boolean getCondition() {
      return this.player.isShiftKeyDown() && this.heldDuration < 200;
   }

   @Override
   public void startUsing() {
      this.getTagExtras().putFloat("cs.keres.xx", (float)(this.calculateXLook(this.player) * (this.heldDuration / 3.0)));
      this.getTagExtras().putFloat("cs.keres.zz", (float)(this.calculateZLook(this.player) * (this.heldDuration / 3.0)));
      float xx = this.getTagExtras().getFloatOr("cs.keres.xx", 0.0F);
      float zz = this.getTagExtras().getFloatOr("cs.keres.zz", 0.0F);
      Vec3 targetPos = this.player.position().add(xx, 0.0, zz);
      this.player.setDeltaMovement(0.0, 1.0 + this.player.position().distanceTo(targetPos) * 0.001, 0.0);
      this.player.setOnGround(false);
   }

   @Override
   public void tickAttack() {
      if (!this.player.onGround()) {
         float xx = this.getTagExtras().getFloatOr("cs.keres.xx", 0.0F);
         float zz = this.getTagExtras().getFloatOr("cs.keres.zz", 0.0F);
         Vec3 targetPos = this.player.position().add(xx, 0.0, zz);
         Vec3 targetDelta = targetPos.subtract(this.player.position()).scale(0.005);
         this.player.setDeltaMovement(this.player.getDeltaMovement().add(targetDelta.x, 0.0, targetDelta.z));

         for (int i = 0; i < 15; i++) {
            ParticleUtil.sendParticle(
               this.level,
               (SimpleParticleType)CSParticleTypes.KERES_ASH.get(),
               this.player.getX(),
               this.player.getY(),
               this.player.getZ(),
               this.level.getRandom().nextGaussian() * 0.1,
               this.level.getRandom().nextGaussian() * 0.1,
               this.level.getRandom().nextGaussian() * 0.1
            );
         }

         this.player.fallDistance = 0.0F;
      } else {
         this.player.setDeltaMovement(0.0, 0.0, 0.0);
         this.player.addEffect(new MobEffectInstance(CSMobEffects.HELLBANE, 60, 1));
         if (!this.level.isClientSide()) {
            SkillCastKeresSmash smash = (SkillCastKeresSmash)((EntityType)CSEntityTypes.KERES_SMASH.get()).create(this.level, EntitySpawnReason.TRIGGERED);
            smash.setOwnerUUID(this.player.getUUID());
            smash.snapTo(this.player.position());
            smash.damage = this.calculateAttributeDependentDamage(this.player, this.stack, 1.5F);
            this.level.addFreshEntity(smash);
         }

         this.baseStop();
      }
   }

   @Override
   public void stopUsing() {
   }
}
