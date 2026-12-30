package org.thecelestialworkshop.celestisynth.common.item.weapons;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.frostbound.FrostboundCryogenesisAttack;
import org.thecelestialworkshop.celestisynth.common.attack.frostbound.FrostboundDanceAttack;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.api.item.SwingParticleContainer;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualAnimation;
import org.thecelestialworkshop.celestisynth.common.entity.helper.skinset.FrostboundSlashSkinSet;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.FrostboundShard;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;

public class FrostboundItem extends SkilledSwordItem implements CSGeoItem {
   public static CSVisualAnimation SPECIAL_ICE_CAST = new CSVisualAnimation("animation.cs_effect.special_ice_cast", 40);

   public FrostboundItem(ToolMaterial pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "frostbound";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int dur) {
      return ImmutableList.of(new FrostboundDanceAttack(player, stack), new FrostboundCryogenesisAttack(player, stack));
   }

   @Nullable
   @Override
   public SwingParticleContainer getSwingContainer(LivingEntity holder, ItemStack stack) {
      return new SwingParticleContainer(ParticleTypes.SNOWFLAKE, 1.5F);
   }

   @Override
   public int getSkillsAmount() {
      return 2;
   }

   @Override
   public int getPassiveAmount() {
      return 1;
   }

   public void hurtEnemy(ItemStack itemStack, LivingEntity entity, LivingEntity source) {
      CSEntityCapabilityProvider.get(entity).ifPresent(data -> data.setFrostbound(100));
      entity.playSound(SoundEvents.PLAYER_HURT_FREEZE);
      super.hurtEnemy(itemStack, entity, source);
   }

   public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
      super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);
      int dur = this.getUseDuration(pStack, pLivingEntity) - pRemainingUseDuration;
      if (dur % 10 == 0) {
         for (int i = 0; i <= pLevel.getRandom().nextInt(2); i++) {
            if (pLivingEntity instanceof Player player) {
               double xx = pLevel.getRandom().nextGaussian() * 3.0;
               double yy = pLevel.getRandom().nextDouble() * 2.0;
               double zz = pLevel.getRandom().nextGaussian() * 3.0;
               this.shootShard(player, pStack, xx, yy, zz);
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

   public void shootShard(Player player, ItemStack stack, double xx, double yy, double zz) {
      FrostboundSlashSkinSet skinSet = FrostboundSlashSkinSet.of(stack, player);
      shootShard(this, stack, player, player.level(), xx, yy, zz);
      if (getShard(player) != ItemStack.EMPTY) {
         float pitch = (float)(player.getRandom().nextGaussian() * 0.5);
         player.playSound(skinSet.frozenShardPulseSound(), 0.2F, 1.0F + pitch);
      }
   }

   public static void shootShard(CSWeaponUtil util, ItemStack stack, Player player, Level level, double xx, double yy, double zz) {
      FrostboundSlashSkinSet skinSet = FrostboundSlashSkinSet.of(stack, player);
      ItemStack shardStack = getShard(player);
      if (shardStack != ItemStack.EMPTY) {
         LivingEntity target = null;
         List<Entity> list = util.iterateEntities(level, util.createAABB(player.blockPosition().above(), 36.0))
            .stream()
            .filter(entity -> entity instanceof LivingEntity && entity != player && player.hasLineOfSight(entity))
            .toList();
         if (!list.isEmpty()) {
            int indexLucky = level.getRandom().nextInt(list.size());
            if (list.get(indexLucky) instanceof LivingEntity indexLuckyLiving) {
               target = indexLuckyLiving;
            }
         }

         if (target != null) {
            FrostboundShard shard = new FrostboundShard((EntityType<? extends ThrowableProjectile>)CSEntityTypes.FROSTBOUND_SHARD.get(), player, level);
            shard.snapTo(player.getX() + xx, shard.getY() + yy, player.getZ() + zz);
            CSEffectEntity.createInstance(player, null, skinSet.frozenShardPulseEffect(), xx, yy + 3.0, zz);
            double d0 = target.getX() - (player.getX() + xx);
            double d1 = target.getY(0.33333334F) - (shard.getY() + yy);
            double d2 = target.getZ() - (player.getZ() + zz);
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            shard.shoot(d0, d1 + d3 * 0.2F, d2, 1.6F, 5.0F);
            level.addFreshEntity(shard);
            if (!player.getAbilities().instabuild) {
               shardStack.shrink(1);
               if (shardStack.isEmpty()) {
                  player.getInventory().removeItem(shardStack);
               }
            }
         }
      }
   }

   public static ItemStack getShard(Player player) {
      Predicate<ItemStack> predicate = p -> p.getItem() == CSItems.WINTEREIS_SHARD.get();
      ItemStack fromHandStack = ProjectileWeaponItem.getHeldProjectile(player, predicate);
      if (!fromHandStack.isEmpty()) {
         return fromHandStack;
      }

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack fromInventoryStack = player.getInventory().getItem(i);
         if (predicate.test(fromInventoryStack)) {
            return fromInventoryStack;
         }
      }

      return player.getAbilities().instabuild ? new ItemStack((ItemLike)CSItems.WINTEREIS_SHARD.get()) : ItemStack.EMPTY;
   }
}
