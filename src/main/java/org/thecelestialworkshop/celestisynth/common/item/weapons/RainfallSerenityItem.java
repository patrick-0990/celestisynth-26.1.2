package org.thecelestialworkshop.celestisynth.common.item.weapons;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMultimap.Builder;
import dev.shadowsoffire.apothic_attributes.api.ALObjects.Attributes;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.StreamSupport;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.compat.apotheosis.CSCompatAP;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualAnimation;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;
import org.thecelestialworkshop.celestisynth.util.EnchantmentUtil;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;

public class RainfallSerenityItem extends BowItem implements CSWeapon, CSGeoItem {
   public static CSVisualAnimation SPECIAL_RAINFALL = new CSVisualAnimation("animation.cs_effect.special_rainfall", 50);
   public static final String PULL = "cs.pull";
   public static final String PULLING = "cs.pulling";

   public RainfallSerenityItem(Properties pProperties) {
      super(pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "rainfall_serenity";
   }

   @Override
   public String texture(ItemStack stack) {
      CompoundTag data = StackTagUtil.elementOrNull(stack, "csExtras");
      if (data == null) {
         return "rainfall_serenity";
      } else {
         float pull = data.getFloat("cs.pull");
         float pulling = data.getFloat("cs.pulling");
         if (pulling == 1.0F && pull >= 1.0F) {
            return "rainfall_serenity_pulling_2";
         } else if (pulling == 1.0F && pull >= 0.5) {
            return "rainfall_serenity_pulling_1";
         } else {
            return pulling >= 1.0F ? "rainfall_serenity_pulling_0" : "rainfall_serenity";
         }
      }
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public int getPassiveAmount() {
      return 0;
   }

   @Override
   public int getSkillsAmount() {
      return 4;
   }

   public void addExtraAttributes(Builder<Attribute, AttributeModifier> map) {
      if (CSIntegrationManager.checkIronsSpellbooks()) {
         map.put(
            (Attribute)AttributeRegistry.SPELL_POWER.get(),
            new AttributeModifier(Celestisynth.prefix("item_spell_power"), 0.075, Operation.ADD_MULTIPLIED_BASE)
         );
         map.put(
            (Attribute)AttributeRegistry.MANA_REGEN.get(), new AttributeModifier(Celestisynth.prefix("item_mana_regen"), 0.1, Operation.ADD_MULTIPLIED_BASE)
         );
      }
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int useDuration) {
      return null;
   }

   public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
      ItemStack heldStack = pPlayer.getItemInHand(pHand);
      CompoundTag elementData = StackTagUtil.element(heldStack, "csController");
      InteractionResultHolder<ItemStack> ret = EventHooks.onArrowNock(heldStack, pLevel, pPlayer, pHand, true);
      if (ret != null) {
         return ret;
      }

      if (!pPlayer.isShiftKeyDown()) {
         pPlayer.startUsingItem(pHand);
         elementData.putBoolean("cs.hasAnimationBegun", true);
         if (pHand == InteractionHand.MAIN_HAND) {
            AnimationManager.playAnimation(pLevel, (PlayerAnimationContainer)CSPlayerAnimations.ANIM_RAINFALL_AIM_RIGHT.get());
         } else {
            AnimationManager.playAnimation(pLevel, (PlayerAnimationContainer)CSPlayerAnimations.ANIM_RAINFALL_AIM_LEFT.get());
         }

         return InteractionResultHolder.consume(heldStack);
      } else if (!pPlayer.getCooldowns().isOnCooldown(this)) {
         this.shiftSkill(pLevel, pPlayer);
         pPlayer.getCooldowns().addCooldown(this, 200);
         return InteractionResultHolder.success(heldStack);
      } else {
         return InteractionResultHolder.fail(heldStack);
      }
   }

   public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
      super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
      if (pEntity instanceof LivingEntity living) {
         if (living.getUseItem() != pStack) {
            this.attackExtras(pStack).putFloat("cs.pull", 0.0F);
            this.attackExtras(pStack).putFloat("cs.pulling", 0.0F);
         } else {
            this.attackExtras(pStack)
               .putFloat(
                  "cs.pull",
                  (pStack.getUseDuration(living) - living.getUseItemRemainingTicks()) / ((RainfallSerenityItem)pStack.getItem()).getDrawSpeed(living, pStack)
               );
            this.attackExtras(pStack).putFloat("cs.pulling", 1.0F);
         }
      }
   }

   public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
      super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);
      pLivingEntity.setYBodyRot(pLivingEntity.getYRot());
   }

   public void shiftSkill(Level level, Player player) {
      CSEffectEntity.createInstance(
         player, null, (CSVisualType)CSVisualTypes.RAINFALL_VANISH.get(), this.calculateXLook(player) * 3.0, 1.0, this.calculateZLook(player) * 3.0
      );
      CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.RAINFALL_VANISH_CIRCLE.get(), 0.0, -1.5, 0.0);
      player.playSound((SoundEvent)CSSoundEvents.VANISH.get());
      player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MOVEMENT_SPEED, 100, 3));
      player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.INVISIBILITY, 100, 0));
      CSEntityCapabilityProvider.get(player).ifPresent(data -> data.setTrueInvisibility(100));
      if (level instanceof ServerLevel server) {
         for (Mob mob : StreamSupport.stream(server.getAllEntities().spliterator(), false)
            .filter(e -> e instanceof Mob)
            .map(Mob.class::cast)
            .filter(m -> m.getTarget() == player)
            .toList()) {
            mob.setTarget(null);
         }
      }
   }

   public void release(
      ItemStack pStack,
      Level pLevel,
      LivingEntity pEntityLiving,
      int pTimeLeft,
      Player player,
      float charge,
      ArrowItem arrowitem,
      ItemStack projectileStack,
      AbstractArrow existingArrow
   ) {
      int mult = EnchantmentUtil.level(pStack, Enchantments.MULTISHOT);
      if (mult > 0) {
         for (int i = 1; i < mult + 1; i++) {
            this.createAndShootArrow(pLevel, player, charge, existingArrow, arrowitem, projectileStack, pStack, 15.0F * i);
            this.createAndShootArrow(pLevel, player, charge, existingArrow, arrowitem, projectileStack, pStack, -15.0F * i);
         }
      }
   }

   private void createAndShootArrow(
      Level pLevel, Player player, float charge, AbstractArrow existingArrow, ArrowItem arrowitem, ItemStack projectileStack, ItemStack pStack, float yOffset
   ) {
      AbstractArrow clone = arrowitem.createArrow(pLevel, projectileStack, player, pStack);
      clone = this.customArrow(clone, projectileStack, pStack);
      this.transferPropertiesToClone(existingArrow, clone);
      Vec3 vec31 = player.getUpVector(1.0F);
      Quaternionf quaternionf = new Quaternionf().setAngleAxis(yOffset * (float) (Math.PI / 180.0), vec31.x, vec31.y, vec31.z);
      Vec3 vec3 = player.getViewVector(1.0F);
      Vector3f vector3f = vec3.toVector3f().rotate(quaternionf);
      clone.shoot(vector3f.x(), vector3f.y(), vector3f.z(), charge * 3.0F, 1.0F);
      clone.pickup = Pickup.CREATIVE_ONLY;
      pLevel.addFreshEntity(clone);
   }

   public void transferPropertiesToClone(AbstractArrow existingArrow, AbstractArrow clone) {
      for (Class<?> existingArrowClass = existingArrow.getClass(); existingArrowClass != null; existingArrowClass = existingArrowClass.getSuperclass()) {
         for (Field field : existingArrowClass.getDeclaredFields()) {
            field.setAccessible(true);

            try {
               if (Modifier.isPublic(field.getModifiers()) || field.getName().equals("remainingFireTicks")) {
                  field.set(clone, field.get(existingArrow));
               }
            } catch (IllegalAccessException var9) {
            }
         }
      }

      CompoundTag compoundTag = new CompoundTag();
      existingArrow.addAdditionalSaveData(compoundTag);
      clone.readAdditionalSaveData(compoundTag);
   }

   public void releaseUsingEffect(ItemStack pStack, Level pLevel, LivingEntity player, int pTimeLeft) {
      CompoundTag elementData = StackTagUtil.element(pStack, "csController");
      int useDuration = this.getUseDuration(pStack, player) - pTimeLeft;
      double curPowerFromUse = getPowerForTime(player, pStack, useDuration);
      AnimationManager.playAnimation(pLevel, (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get());
      elementData.putBoolean("cs.hasAnimationBegun", false);
      if (curPowerFromUse >= 1.0) {
         if (curPowerFromUse == 1.0) {
            CSEffectEntity.createInstance(
               player,
               null,
               (CSVisualType)CSVisualTypes.RAINFALL_SHOOT.get(),
               this.calculateXLook(player) * 2.0,
               0.5 + this.calculateYLook(player, 5.0) * 1.0,
               this.calculateZLook(player) * 2.0
            );
            player.setDeltaMovement(player.getDeltaMovement().subtract(this.calculateXLook(player) * 0.5, 0.0, this.calculateZLook(player) * 0.5));
         }

         int amount = 50;
         float expansionMultiplier = 0.5F;

         for (int e = 0; e < amount; e++) {
            RandomSource random = player.getRandom();
            double angle = random.nextDouble() * 2.0 * Math.PI;
            float offX = (float)Math.cos(angle) * expansionMultiplier;
            float offY = (-0.5F + random.nextFloat()) * expansionMultiplier;
            float offZ = (float)Math.sin(angle) * expansionMultiplier;
            ParticleUtil.sendParticles(
               pLevel, (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(), player.getX(), player.getY(), player.getZ(), 0, offX, offY, offZ
            );
         }
      }

      pLevel.playSound(
         null,
         player.getX(),
         player.getY(),
         player.getZ(),
         (SoundEvent)CSSoundEvents.LASER_SHOOT.get(),
         SoundSource.PLAYERS,
         (float)(0.7F * curPowerFromUse),
         (float)(1.0F / (pLevel.getRandom().nextFloat() * 0.4F + 1.2F) + curPowerFromUse * 0.5)
      );
   }

   public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving, int pTimeLeft) {
      this.releaseUsingEffect(pStack, pLevel, pEntityLiving, pTimeLeft);
      super.releaseUsing(pStack, pLevel, pEntityLiving, pTimeLeft);
   }

   public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectileStack, ItemStack weaponStack) {
      RainfallArrow rainfallArrow = new RainfallArrow(arrow);
      rainfallArrow.pickup = Pickup.CREATIVE_ONLY;
      rainfallArrow.setOrigin(arrow.getOwner().position());
      rainfallArrow.setPierceLevel((byte)3);
      rainfallArrow.setImbueQuasar(true);
      rainfallArrow.setStrong(true);
      if (CSIntegrationManager.checkApothicAttributes() && arrow.getOwner() instanceof LivingEntity owner) {
         rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + 3.0 + CSCompatAP.apothValue(Attributes.ARROW_VELOCITY, owner));
      }

      return rainfallArrow;
   }

   public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
      Entity owner = entity.level().getEntity(this.attackExtras(stack).getInt("ownerRF"));
      if (entity.onGround() && owner != null && stack.getDamageValue() < stack.getMaxDamage() - 1) {
         entity.playSound(SoundEvents.ENDER_EYE_DEATH);
         if (!entity.level().isClientSide && owner instanceof Player player) {
            RainfallTurret turret = (RainfallTurret)((EntityType)CSEntityTypes.RAINFALL_TURRET.get()).create(entity.level());
            turret.moveTo(entity.position());
            turret.setOwner(player);
            double healthAdd = turret.getMaxHealth() + EnchantmentUtil.level(stack, Enchantments.UNBREAKING) * 50;
            turret.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(healthAdd);
            turret.setHealth(turret.getMaxHealth());
            entity.level().addFreshEntity(turret);
            turret.setItemData((CompoundTag)stack.save(entity.level().registryAccess(), new CompoundTag()));

            for (int i = 0; i < 16; i++) {
               ParticleUtil.sendParticle(
                  entity.level(),
                  (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
                  entity.position().add(entity.level().random.nextGaussian() * 0.4, 0.0, entity.level().random.nextGaussian() * 0.4),
                  Vec3.ZERO.add(0.0, entity.level().random.nextDouble() * 0.65, 0.0)
               );
            }

            entity.remove(RemovalReason.DISCARDED);
         }
      }

      return super.onEntityItemUpdate(stack, entity);
   }

   public boolean onDroppedByPlayer(ItemStack stack, Player player) {
      this.attackExtras(stack).putInt("ownerRF", player.getId());
      return super.onDroppedByPlayer(stack, player);
   }

   public float getDrawSpeed(LivingEntity entity, ItemStack stack) {
      float piercingEnchLvl = EnchantmentUtil.level(stack, Enchantments.PIERCING);
      float quickEnchLvl = EnchantmentUtil.level(stack, Enchantments.QUICK_CHARGE);
      float apoth_drawSpeed = CSCompatAP.apothRainfallSerenityDrawSpeed(entity);
      return (7.5F + piercingEnchLvl * 10.0F) / ((quickEnchLvl + 1.0F) * 0.6F) + apoth_drawSpeed;
   }

   public static float getPowerForTime(LivingEntity pEntityLiving, ItemStack stack, int pCharge) {
      float totalCharge = pCharge / ((RainfallSerenityItem)stack.getItem()).getDrawSpeed(pEntityLiving, stack);
      totalCharge = (totalCharge * totalCharge + totalCharge * 2.0F) / 3.0F;
      if (totalCharge > 1.0F) {
         totalCharge = 1.0F;
      }

      return totalCharge;
   }

   public int getUseDuration(ItemStack pStack) {
      return 72000;
   }

   public UseAnim getUseAnimation(ItemStack pStack) {
      return UseAnim.NONE;
   }
}
