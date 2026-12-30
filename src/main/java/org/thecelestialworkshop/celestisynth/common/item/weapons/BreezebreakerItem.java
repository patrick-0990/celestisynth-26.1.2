package org.thecelestialworkshop.celestisynth.common.item.weapons;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.breezebreaker.BreezebreakerDualGalestormAttack;
import org.thecelestialworkshop.celestisynth.common.attack.breezebreaker.BreezebreakerGalestormAttack;
import org.thecelestialworkshop.celestisynth.common.attack.breezebreaker.BreezebreakerWheelAttack;
import org.thecelestialworkshop.celestisynth.common.attack.breezebreaker.BreezebreakerWhirlwindAttack;
import org.thecelestialworkshop.celestisynth.common.attack.breezebreaker.BreezebreakerWindRoarAttack;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;

public class BreezebreakerItem extends SkilledSwordItem implements CSGeoItem {
   public static final String BB_COMBO_POINTS = "cs.bbCombo";
   public static final String AT_BUFF_STATE = "cs.bbBuffState";
   public static final String BUFF_STATE_LIMITER = "cs.bbBuffStateLimiter";

   public BreezebreakerItem(ToolMaterial pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "breezebreaker";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int useDuration) {
      return ImmutableList.of(
         new BreezebreakerGalestormAttack(player, stack, useDuration),
         new BreezebreakerDualGalestormAttack(player, stack, useDuration),
         new BreezebreakerWheelAttack(player, stack, useDuration),
         new BreezebreakerWhirlwindAttack(player, stack, useDuration),
         new BreezebreakerWindRoarAttack(player, stack, useDuration)
      );
   }

   @Override
   public int getSkillsAmount() {
      return 5;
   }

   @Override
   public int getPassiveAmount() {
      return 2;
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity owner, @Nullable EquipmentSlot slot) {
      super.csInventoryTick(itemStack, level, owner, slot);
      CompoundTag extrasData = StackTagUtil.element(itemStack, "csExtras");
      if (owner instanceof Player playerOwner && (slot == EquipmentSlot.MAINHAND || playerOwner.getOffhandItem().getItem() instanceof BreezebreakerItem)) {
         this.sendExpandingParticles(level, ParticleTypes.END_ROD, owner.getX(), owner.getY(), owner.getZ(), 1, 0.1F);
      }

      if (extrasData.getBooleanOr("cs.bbBuffState", false)) {
         if (owner instanceof Player player) {
            player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MOVEMENT_SPEED, 2, 1));
            double radius = 1.5 + player.getBbWidth();
            double speed = 0.5;
            double offX = radius * Math.sin(speed * player.tickCount);
            double offY = player.getBbHeight() / 2.0F;
            double offZ = radius * Math.cos(speed * player.tickCount);
            ParticleUtil.sendParticle(
               level, (SimpleParticleType)CSParticleTypes.BREEZEBROKEN.get(), player.getX() + offX, player.getY() + offY, player.getZ() + offZ
            );
         }

         extrasData.putInt("cs.bbBuffStateLimiter", extrasData.getIntOr("cs.bbBuffStateLimiter", 0) + 1);
         if (extrasData.getIntOr("cs.bbBuffStateLimiter", 0) >= 200) {
            extrasData.putBoolean("cs.bbBuffState", false);
            extrasData.putInt("cs.bbCombo", 0);
            extrasData.putInt("cs.bbBuffStateLimiter", 0);
         }
      }
   }

   @Override
   public void onPlayerHurt(LivingIncomingDamageEvent event, ItemStack stack) {
      if (event.getSource() == event.getEntity().damageSources().fall()) {
         event.setCanceled(true);
      } else {
         event.setAmount(event.getAmount() * 1.65F);
      }
   }

   public int getUseDuration(@NotNull ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @NotNull
   public ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
      return ItemUseAnimation.BOW;
   }
}
