package org.thecelestialworkshop.celestisynth.common.item.weapons;

import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.solaris.SolarisFullRoundAttack;
import org.thecelestialworkshop.celestisynth.common.attack.solaris.SolarisSoulDashAttack;
import org.thecelestialworkshop.celestisynth.api.item.SwingParticleContainer;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.SolarisBomb;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;

public class SolarisItem extends SkilledSwordItem implements CSGeoItem {
   public SolarisItem(ToolMaterial pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "solaris";
   }

   @Override
   public String texture(ItemStack stack) {
      CompoundTag data = StackTagUtil.elementOrNull(stack, "csController");
      return data != null && data.getBooleanOr("cs.hasStartedSoulDash", false) ? "solaris_soul" : "solaris";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int dur) {
      return ImmutableList.of(new SolarisFullRoundAttack(player, stack), new SolarisSoulDashAttack(player, stack));
   }

   @Nullable
   @Override
   public SwingParticleContainer getSwingContainer(LivingEntity holder, ItemStack stack) {
      return new SwingParticleContainer((ParticleType<?>)CSParticleTypes.SOLARIS_FLAME.get(), 0.8F);
   }

   @Override
   public int getSkillsAmount() {
      return 2;
   }

   @Override
   public int getPassiveAmount() {
      return 2;
   }

   public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
      super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);
      int dur = this.getUseDuration(pStack, pLivingEntity) - pRemainingUseDuration;
      double xV = Mth.sin(dur) * 3.0F;
      double zV = Mth.cos(dur) * 3.0F;
      ParticleUtil.sendParticle(
         pLevel, ParticleTypes.POOF, pLivingEntity.getX() + xV, pLivingEntity.getY() + 1.5, pLivingEntity.getZ() + zV, xV * 0.05, 0.0, zV * 0.05
      );
      if (dur % 40 == 0) {
         pLivingEntity.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get(), 0.2F, (float)(1.0 + pLevel.getRandom().nextGaussian() * 0.25));
      }

      if (dur % 30 == 0 && pLevel instanceof ServerLevel server) {
         List<SolarisBomb> bombs = SolarisBomb.getAllBombsOwnedBy(pLivingEntity, server).filter(e -> e.distanceToSqr(pLivingEntity) <= 32.0).toList();
         if (bombs.size() < 5) {
            SolarisBomb bomb = new SolarisBomb((EntityType<? extends ThrowableProjectile>)CSEntityTypes.SOLARIS_BOMB.get(), pLivingEntity, pLevel);
            bomb.setOwner(pLivingEntity);
            bomb.playSound(SoundEvents.BLAZE_SHOOT);
            pLevel.addFreshEntity(bomb);

            for (int i = 0; i < 360; i++) {
               double xI = Mth.sin(i) * 3.0F;
               double zI = Mth.cos(i) * 3.0F;
               ParticleUtil.sendParticle(
                  pLevel, ParticleTypes.FLAME, pLivingEntity.getX(), pLivingEntity.getY() + 1.2, pLivingEntity.getZ(), xI * 0.05, 0.0, zI * 0.05
               );
            }
         }
      }
   }

   public int getUseDuration(@NotNull ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @NotNull
   public ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
      return ItemUseAnimation.TOOT_HORN;
   }

   public void hurtEnemy(ItemStack itemStack, LivingEntity entity, LivingEntity source) {
      entity.igniteForSeconds(5.0F);
      super.hurtEnemy(itemStack, entity, source);
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
      if (entity instanceof Player player && (slot == EquipmentSlot.MAINHAND || player.getOffhandItem().getItem() instanceof SolarisItem)) {
         player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.FIRE_RESISTANCE, 2, 0));
      }

      super.csInventoryTick(itemStack, level, entity, slot);
   }
}
