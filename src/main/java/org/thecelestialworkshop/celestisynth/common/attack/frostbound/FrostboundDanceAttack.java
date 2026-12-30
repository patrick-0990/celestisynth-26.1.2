package org.thecelestialworkshop.celestisynth.common.attack.frostbound;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class FrostboundDanceAttack extends FrostboundAttack {
   public FrostboundDanceAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_FROSTBOUND_TRIPLE_SLASH.get();
   }

   @Override
   public int getCooldown() {
      return 160;
   }

   @Override
   public int getAttackStopTime() {
      return 50;
   }

   @Override
   public boolean getCondition() {
      return !this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.player.setDeltaMovement(0.0, 0.75, 0.0);
      this.player.playSound((SoundEvent)CSSoundEvents.HOP.get());
   }

   @Override
   public void tickAttack() {
      double xP = this.calculateXLook(this.player) * 1.5;
      double zP = this.calculateZLook(this.player) * 1.5;
      if (this.getTimerProgress() == 12) {
         this.performImpact(xP, zP);
         this.shootShard(4);
      }

      if (this.getTimerProgress() == 20) {
         this.performIceSlash(0, xP, zP);
         this.shootShard(3);
      } else if (this.getTimerProgress() == 30) {
         this.performIceSlash(1, xP, zP);
         this.shootShard(3);
      } else if (this.getTimerProgress() == 40) {
         this.performIceSlash(2, xP, zP);
         this.shootShard(6);
      }
   }

   public void performImpact(double xOffset, double zOffset) {
      Pair<SoundEvent, SoundEvent> sound = Pair.of((SoundEvent)CSSoundEvents.SWORD_CLASH.get(), SoundEvents.PLAYER_HURT_FREEZE);
      ParticleType<?> particle = ParticleTypes.SNOWFLAKE;
      CSVisualType impact = (CSVisualType)CSVisualTypes.FROSTBOUND_IMPACT_CRACK.get();
      BlockPos groundPos = this.getFloorPositionUnderPlayer(this.level, this.player.blockPosition());
      this.player.setDeltaMovement(0.0, groundPos.getY() - this.player.getY(), 0.0);
      this.playSoundAt(this.level, SoundEvents.GLASS_BREAK, groundPos);
      this.playSoundAt(this.level, (SoundEvent)sound.getFirst(), groundPos);
      CSEffectEntity.createInstanceLockedPos(this.player, null, impact, this.player.getX() + xOffset, groundPos.getY() - 0.75, this.player.getZ() + zOffset);

      for (int i = 0; i < 360; i += 4) {
         double xI = xOffset + Mth.sin(i) * 3.0F;
         double zI = zOffset + Mth.cos(i) * 3.0F;
         ParticleUtil.sendParticles(this.level, particle, this.player.getX() + xI, groundPos.getY() + 1.5, this.player.getZ() + zI, 1, xI / 5.0, 0.0, zI / 5.0);
      }

      if (this.level.isClientSide()) {
         this.shakeScreens(this.player, 5, 4, 0.0015F);
      }

      for (Entity entity : this.iterateEntities(this.level, this.createAABB(groundPos.offset((int)xOffset, 1, (int)zOffset), 6.0, 3.0))) {
         if (entity instanceof LivingEntity target && entity != this.player) {
            this.attributeDependentAttack(this.player, target, this.stack, 1.5F, AttackHurtTypes.REGULAR);
            CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setFrostbound(100));
            entity.playSound((SoundEvent)sound.getSecond());
         }
      }
   }

   public void performIceSlash(int slashIndex, double xOffset, double zOffset) {
      Pair<SoundEvent, SoundEvent> sound = Pair.of((SoundEvent)CSSoundEvents.FROZEN_SLASH.get(), SoundEvents.PLAYER_HURT_DROWN);
      ParticleType<?> particle = ParticleTypes.SNOWFLAKE;

      CSVisualType slash = switch (slashIndex) {
         case 1 -> (CSVisualType)CSVisualTypes.FROSTBOUND_SLASH_INVERTED.get();
         case 2 -> (CSVisualType)CSVisualTypes.FROSTBOUND_SLASH_LARGE.get();
         default -> (CSVisualType)CSVisualTypes.FROSTBOUND_SLASH.get();
      };
      this.playSoundAt(this.level, (SoundEvent)sound.getFirst(), this.player.blockPosition().offset((int)xOffset, 0, (int)zOffset));
      CSEffectEntity.createInstance(this.player, this.player, slash, xOffset, slashIndex == 2 ? 0.15 : 0.25, zOffset);

      for (int i = 0; i < 360; i += 4) {
         double sizeMult = slashIndex == 2 ? 1.5 : 0.5;
         double xI = xOffset + Mth.sin(i) * 3.0F;
         double zI = zOffset + Mth.cos(i) * 3.0F;
         ParticleUtil.sendParticle(
            this.level, particle, this.player.getX() + xI, this.player.getY() + 0.5, this.player.getZ() + zI, Mth.sin(i) * sizeMult, 0.0, Mth.cos(i) * sizeMult
         );
      }

      for (Entity entity : this.iterateEntities(
         this.level, this.createAABB(this.player.blockPosition().offset((int)xOffset, 1, (int)zOffset), slashIndex == 2 ? 8.0 : 5.0, 3.0)
      )) {
         if (entity instanceof LivingEntity target && entity != this.player) {
            this.attributeDependentAttack(this.player, target, this.stack, 1.7F, AttackHurtTypes.REGULAR);
            CSEntityCapabilityProvider.get(target).ifPresent(data -> data.setFrostbound(60));
            entity.playSound((SoundEvent)sound.getSecond());
         }
      }

      this.player.setDeltaMovement(this.calculateXLook(this.player) * 1.5, 0.25, this.calculateZLook(this.player) * 1.5);
   }

   @Override
   public void stopUsing() {
   }
}
