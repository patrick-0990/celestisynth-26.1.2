package org.thecelestialworkshop.celestisynth.common.events;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.CSArmorItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.compat.CompatRegistryManager;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.SolarisBomb;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastPoltergeistWard;
import org.thecelestialworkshop.celestisynth.common.item.weapons.BreezebreakerItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSMobEffects;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.EntityTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

public class CSCommonMiscEvents {
   @SubscribeEvent
   public static void onLivingTickEvent(Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         CSEntityCapabilityProvider.get(entity)
            .ifPresent(
               data -> {
                  if (data.getQuasarImbueSource() != null) {
                     double radius = 0.5 + entity.getBbWidth();
                     double speed = 0.1;
                     double offX = radius * Math.sin(speed * entity.tickCount);
                     double offY = -Math.sin(entity.tickCount) * 0.2;
                     double offZ = radius * Math.cos(speed * entity.tickCount);
                     ParticleUtil.sendParticle(
                        entity.level(),
                        (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
                        entity.getX() + offX,
                        entity.getY() + offY + 1.0,
                        entity.getZ() + offZ
                     );
                  }

                  if (data.getQuasarImbueTime() <= 0) {
                     data.clearQuasarImbue();
                  } else {
                     data.decreaseQuasarImbueTime();
                  }

                  if (data.getPhantomTagTime() <= 0) {
                     data.clearPhantomTag();
                  } else {
                     data.decreasePhantomTagTime();
                  }

                  if (data.getTrueInvisibility() > 0) {
                     data.decreaseTrueInvisibility();
                  }

                  if (data.getFrostbound() > 0) {
                     if (entity.tickCount % 10 == 0) {
                        entity.setTicksFrozen(10);
                     }

                     entity.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.SLOWNESS, 2, 4));
                     entity.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.WEAKNESS, 2, 1));
                     entity.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MINING_FATIGUE, 2, 4));
                     double radius = 0.8 + entity.getBbWidth();
                     double speed = 0.2;
                     double offX = radius * Math.sin(speed * entity.tickCount);
                     double offY = 1.0;
                     double offZ = radius * Math.cos(speed * entity.tickCount);
                     ParticleUtil.sendParticle(entity.level(), ParticleTypes.SNOWFLAKE, entity.getX() + offX, entity.getY() + offY, entity.getZ() + offZ);
                     if (entity.is(EntityTypes.FROSTBOUND_SENSITIVE) && entity.tickCount % 5 == 0) {
                        entity.hurt(entity.damageSources().freeze(), 2.0F);
                     }

                     if (entity.isOnFire()) {
                        if (entity.tickCount % 10 == 0) {
                           entity.playSound(SoundEvents.FIRE_EXTINGUISH);
                        }

                        data.decreaseFrostbound(5);
                     } else {
                        data.decreaseFrostbound();
                     }
                  }
               }
            );
      }
   }

   @SubscribeEvent
   public static void onWeaponCrit(CriticalHitEvent event) {
   }

   @SubscribeEvent
   public static void giveItemAttributes(ItemAttributeModifierEvent event) {
      CompatRegistryManager.manageCompatAttributes(event);
   }

   @SubscribeEvent
   public static void onLivingHealEvent(LivingHealEvent event) {
      if (event.getEntity().hasEffect(CSMobEffects.CURSEBANE)) {
         event.setAmount((float)(event.getAmount() / (1.0 + event.getEntity().getEffect(CSMobEffects.CURSEBANE).getAmplifier() * 2.4)));
      }

      if (event.getEntity().hasEffect(CSMobEffects.HELLBANE)) {
         event.setAmount((float)(event.getAmount() * (1.0 + event.getEntity().getEffect(CSMobEffects.HELLBANE).getAmplifier() * 1.6)));
      }
   }

   @SubscribeEvent
   public static void onLivingIncomingDamageEvent(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      ItemStack itemR = entity.getMainHandItem();
      ItemStack itemL = entity.getOffhandItem();
      if (itemR.getItem() instanceof CSWeapon cs && itemL.getItem() instanceof CSWeapon cs2) {
         cs.onPlayerHurt(event, itemR);
         cs2.onPlayerHurt(event, itemL);
      } else if (itemR.getItem() instanceof CSWeapon cs) {
         cs.onPlayerHurt(event, itemR);
      } else if (itemL.getItem() instanceof CSWeapon cs) {
         cs.onPlayerHurt(event, itemR);
      }

      CSArmorItem.hurtWearer(event);
      SolarisBomb.handleHurtEvent(event);
   }

   @SubscribeEvent
   public static void onLivingCritEvent(CriticalHitEvent event) {
      if (event.getTarget() instanceof Traverser traverser && event.isVanillaCritical()) {
         traverser.resetAnimationTick();
         traverser.setAction(5);
      }
   }

   @SubscribeEvent
   public static void onLivingDeathEvent(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         CSWeaponUtil.disableRunningWeapon(player);
      }

      CSEntityCapabilityProvider.get(event.getEntity())
         .ifPresent(
            data -> {
               if (data.getPhantomTagSource() instanceof Player playerx) {
                  SkillCastPoltergeistWard poltergeistProjectile = (SkillCastPoltergeistWard)((EntityType)CSEntityTypes.POLTERGEIST_WARD.get())
                     .create(event.getEntity().level(), EntitySpawnReason.TRIGGERED);
                  poltergeistProjectile.setOwnerUUID(playerx.getUUID());
                  poltergeistProjectile.snapTo(event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ());
                  event.getEntity().level().addFreshEntity(poltergeistProjectile);
               }
            }
         );
   }

   @SubscribeEvent
   public static void onPlayerCopy(Clone event) {
      if (event.isWasDeath()) {
         CSWeaponUtil.disableRunningWeapon(event.getEntity());
      }
   }

   @SubscribeEvent
   public static void onLivingFallEvent(LivingFallEvent event) {
      LivingEntity entity = event.getEntity();
      Item itemR = entity.getMainHandItem().getItem();
      Item itemL = entity.getOffhandItem().getItem();
      if (entity instanceof Player player && player.level().isClientSide()) {
         AnimationManager.playAnimation((PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get(), 1);
      }

      if (itemR instanceof BreezebreakerItem || itemL instanceof BreezebreakerItem) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLivingJumpEvent(LivingJumpEvent event) {
      LivingEntity entity = event.getEntity();
      Item itemR = entity.getMainHandItem().getItem();
      Item itemL = entity.getOffhandItem().getItem();
      if ((itemR instanceof BreezebreakerItem || itemL instanceof BreezebreakerItem) && entity instanceof Player player) {
         if (entity.level().isClientSide()) {
            AnimationManager.playAnimation((PlayerAnimationContainer)CSPlayerAnimations.ANIM_BREEZEBREAKER_JUMP.get(), 1);
         }

         player.playSound((SoundEvent)CSSoundEvents.HOP.get());
         if (itemR instanceof CSWeapon wp) {
            wp.sendExpandingParticles(entity.level(), ParticleTypes.SMOKE, player.blockPosition(), 75, 0.35F);
         } else {
            CSWeapon wp = (CSWeapon)itemL;
            wp.sendExpandingParticles(entity.level(), ParticleTypes.SMOKE, player.blockPosition(), 75, 0.35F);
         }

         player.setDeltaMovement(entity.getDeltaMovement().multiply(2.75, 2.25, 2.75));
      }
   }

   @SubscribeEvent
   public static void onPlayerLoggedInEvent(PlayerLoggedInEvent event) {
      Inventory inv = event.getEntity().getInventory();
      // Armor and offhand live in the player's equipment since 1.21.5; the container view covers every slot.
      ObjectArrayList<ItemStack> invCompartments = new ObjectArrayList<>();
      for (int slot = 0; slot < inv.getContainerSize(); slot++) {
         invCompartments.add(inv.getItem(slot));
      }
      ObjectListIterator var3 = invCompartments.iterator();

      while (var3.hasNext()) {
         ItemStack stack = (ItemStack)var3.next();
         if (!stack.isEmpty() && StackTagUtil.elementOrNull(stack, "csController") != null) {
            StackTagUtil.root(stack).remove("csController");
         }
      }
   }
}
