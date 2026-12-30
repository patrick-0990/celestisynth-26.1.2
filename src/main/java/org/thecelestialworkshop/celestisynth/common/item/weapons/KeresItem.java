package org.thecelestialworkshop.celestisynth.common.item.weapons;

import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.ImmutableList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.keres.KeresRendAttack;
import org.thecelestialworkshop.celestisynth.common.attack.keres.KeresSlashAttack;
import org.thecelestialworkshop.celestisynth.common.attack.keres.KeresSmashAttack;
import org.thecelestialworkshop.celestisynth.api.item.SwingParticleContainer;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresShadow;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;

public class KeresItem extends SkilledSwordItem implements CSGeoItem {
   public static final String PASSIVE_STACK = "cs.keresStack";

   public KeresItem(ToolMaterial pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "keres";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int dur) {
      return ImmutableList.of(new KeresSlashAttack(player, stack, dur), new KeresRendAttack(player, stack, dur), new KeresSmashAttack(player, stack, dur));
   }

   @Nullable
   @Override
   public SwingParticleContainer getSwingContainer(LivingEntity holder, ItemStack stack) {
      return holder.hasEffect(CSMobEffects.HELLBANE) && holder.getRandom().nextInt(5) == 1
         ? new SwingParticleContainer((ParticleType<?>)CSParticleTypes.KERES_OMEN.get(), 2.8F)
         : new SwingParticleContainer((ParticleType<?>)CSParticleTypes.KERES_ASH.get(), 2.8F);
   }

   @Override
   public int getSkillsAmount() {
      return 3;
   }

   @Override
   public int getPassiveAmount() {
      return 3;
   }

   @Override
   public void startUsing(Level level, Player player, InteractionHand interactionHand) {
      super.startUsing(level, player, interactionHand);
      int layer = interactionHand == InteractionHand.OFF_HAND ? 0 : 2;
      AnimationManager.playAnimation(level, (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_CHARGE.get(), layer);
   }

   public void onUseTick(Level pLevel, LivingEntity pEntity, ItemStack pStack, int pRemainingUseDuration) {
      super.onUseTick(pLevel, pEntity, pStack, pRemainingUseDuration);
      int dur = this.getUseDuration(pStack, pEntity) - pRemainingUseDuration;
      int durThreshold = dur >= 200 ? 15 : 30;
      if (dur % durThreshold == 0) {
         float sacrificeThreshold = 1.0F;
         if (pEntity.getHealth() - sacrificeThreshold > 0.0F && !this.isCreativeOrSpectator(pEntity)) {
            pEntity.setHealth(pEntity.getHealth() - sacrificeThreshold);
            if (pEntity instanceof Player player) {
               player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + 1.0F);
            }

            this.sacrificeEffect(pLevel, pEntity, dur);
         } else if (!this.isCreativeOrSpectator(pEntity)) {
            if (pEntity instanceof Player player) {
               player.getCooldowns().addCooldown(pStack, 20);
               AnimationManager.playAnimation(pLevel, (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get());
               if (pLevel.isClientSide()) {
                  player.sendOverlayMessage(Component.translatable("item.celestisynth.keres.notice").withStyle(ChatFormatting.RED));
               }
            }

            pEntity.stopUsingItem();
         } else {
            this.sacrificeEffect(pLevel, pEntity, dur);
         }
      }

      if (pEntity instanceof Player player && player.isShiftKeyDown() && dur < 200) {
         for (int i = 0; i < 22.5; i++) {
            ParticleUtil.sendParticle(
               pLevel,
               (SimpleParticleType)CSParticleTypes.KERES_OMEN.get(),
               player.getX() + this.calculateXLook(player) * (dur / 3.0) + Mth.sin(i) * 5.0F,
               player.getY(),
               player.getZ() + this.calculateZLook(player) * (dur / 3.0) + Mth.cos(i) * 5.0F,
               -Mth.sin(i) * 0.3,
               0.5,
               -Mth.cos(i) * 0.3
            );
         }
      }

      if (dur >= 200) {
         if (pEntity instanceof Player player) {
            this.shakeScreensForNearbyPlayers(player, pLevel, 12.0, 30, 15, 0.01F);
         }

         ParticleUtil.sendParticle(pLevel, ParticleTypes.FLASH, pEntity.getX(), pEntity.getY() + 4.0, pEntity.getZ());
      }
   }

   public void sacrificeEffect(Level pLevel, LivingEntity pEntity, int dur) {
      pEntity.playSound((SoundEvent)CSSoundEvents.HEARTBEAT.get(), 1.0F, (float)(1.0 + pLevel.getRandom().nextGaussian() * 0.2));
      if (dur > 0) {
         this.pulseImageOnUI(pEntity, "keres_carnage_" + pLevel.getRandom().nextInt(3), 0);
      }

      if (pEntity instanceof Player player) {
         player.sendOverlayMessage(Component.translatable("item.celestisynth.keres.notice1").withStyle(ChatFormatting.RED));
      }

      for (int i = 0; i < 10; i++) {
         float xr = pLevel.getRandom().nextFloat();
         float zr = pLevel.getRandom().nextFloat();
         ParticleUtil.sendParticle(pLevel, ParticleTypes.SMOKE, pEntity.position().add(xr, 0.0, zr), Vec3.ZERO.add(0.0, 0.5 * pLevel.getRandom().nextFloat(), 0.0));
      }
   }

   public boolean isCreativeOrSpectator(Entity target) {
      return !(target instanceof Player player) ? false : player.isCreative() || player.isSpectator();
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
      super.csInventoryTick(itemStack, level, entity, slot);
      if (slot == EquipmentSlot.MAINHAND) {
         if (entity instanceof LivingEntity source && source.hasEffect(CSMobEffects.HELLBANE)) {
            double xSin = Mth.sin((float)(0.2 * source.tickCount)) * 3.0F;
            double zCos = Mth.cos((float)(0.2 * source.tickCount)) * 3.0F;
            ParticleUtil.sendParticle(
               level, (SimpleParticleType)CSParticleTypes.KERES_ASH.get(), entity.getX() + xSin, entity.getY() + 1.0, entity.getZ() + zCos
            );
            ParticleUtil.sendParticle(
               level, (SimpleParticleType)CSParticleTypes.KERES_ASH.get(), entity.getX() - xSin, entity.getY() + 1.0, entity.getZ() - zCos
            );
            if (source.tickCount % 10 == 0) {
               if (!level.isClientSide()) {
                  KeresShadow shadow = new KeresShadow((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_SHADOW.get(), source, level);
                  shadow.snapTo(source.getX(), shadow.getY() - 1.0, source.getZ());
                  LivingEntity observedLivingTarget = this.getLookedAtEntity(source, 128.0) instanceof LivingEntity observedLiving ? observedLiving : null;
                  if (observedLivingTarget != null) {
                     shadow.setHomingTarget(observedLivingTarget);
                  }

                  shadow.damage = this.calculateAttributeDependentDamage(source, itemStack, 0.2F);
                  shadow.shootFromRotation(
                     source, (float)(source.getRandom().nextGaussian() * 180.0), -15.0F - (float)(source.getRandom().nextDouble() * 75.0), 0.0F, 1.0F, 0.0F
                  );
                  shadow.setDeltaMovement(level.getRandom().nextGaussian() * 0.25, 0.4, level.getRandom().nextGaussian() * 0.25);
                  level.addFreshEntity(shadow);
               }

               source.playSound(SoundEvents.WITHER_SHOOT, 0.1F, 1.5F + source.getRandom().nextFloat() * 0.5F);
            }
         }
      } else {
         this.attackController(itemStack).putInt("cs.keresStack", 0);
      }
   }

   public void hurtEnemy(ItemStack itemStack, LivingEntity entity, LivingEntity source) {
      super.hurtEnemy(itemStack, entity, source);
      // 26.1: hurtEnemy only runs after a successful hit (1.21.1 returned true here for swords).
      {
         double lifesteal = 0.35;
         if (source.hasEffect(CSMobEffects.HELLBANE)) {
            lifesteal = 0.85;
         }

         source.heal((float)lifesteal);
         this.attackController(itemStack).putInt("cs.keresStack", this.attackController(itemStack).getIntOr("cs.keresStack", 0) + 1);
         if (this.attackController(itemStack).getIntOr("cs.keresStack", 0) >= 5) {
            if (source instanceof Player player) {
               player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(itemStack));
            }

            source.addEffect(new MobEffectInstance(CSMobEffects.HELLBANE, 100, 0));
            this.attackController(itemStack).putInt("cs.keresStack", 0);
         }
      }
   }

   public int getUseDuration(@NotNull ItemStack stack, LivingEntity entity) {
      return 72000;
   }
}
