package org.thecelestialworkshop.celestisynth.common.item.weapons;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.cresentia.CrescentiaBarrageAttack;
import org.thecelestialworkshop.celestisynth.common.attack.cresentia.CrescentiaDragonAttack;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;

public class CrescentiaItem extends SkilledSwordItem implements CSGeoItem {
   public CrescentiaItem(ToolMaterial pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "crescentia";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int dur) {
      return ImmutableList.of(new CrescentiaBarrageAttack(player, stack), new CrescentiaDragonAttack(player, stack));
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
      entity.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
      super.hurtEnemy(itemStack, entity, source);
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
      if (entity instanceof Player player && (slot == EquipmentSlot.MAINHAND || player.getOffhandItem().getItem() instanceof CrescentiaItem)) {
         player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.DAMAGE_RESISTANCE, 2, 0));
      }

      super.csInventoryTick(itemStack, level, entity, slot);
   }

   public static void createCrescentiaFirework(ItemStack itemStack, Level level, Player player, double x, double y, double z, boolean isBig) {
      RandomSource random = level.getRandom();
      ParticleType<?>[] particleTypes = new ParticleType[]{
         (ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_PURPLE.get(),
         (ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_PINK.get(),
         (ParticleType)CSParticleTypes.CRESCENTIA_FIREWORK_BLUE.get()
      };
      ParticleType<?> firework = particleTypes[random.nextInt(particleTypes.length)];

      for (int i = 0; i < 45; i++) {
         double xx = random.nextGaussian() * (isBig ? 0.15 : 0.05);
         double yy = random.nextGaussian() * (isBig ? 0.15 : 0.05);
         double zz = random.nextGaussian() * (isBig ? 0.15 : 0.05);
         ParticleUtil.sendParticle(level, firework, x, y, z, xx, yy, zz);
      }

      ParticleUtil.sendParticle(level, ParticleTypes.FLASH, x, y, z);
      player.playSound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.0F, 0.5F + random.nextFloat());
   }
}
