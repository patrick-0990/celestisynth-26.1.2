package org.thecelestialworkshop.celestisynth.common.item.weapons;

import com.google.common.collect.ImmutableList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.attack.poltergeist.PoltergeistBarrierCallAttack;
import org.thecelestialworkshop.celestisynth.common.attack.poltergeist.PoltergeistCosmicSteelAttack;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledAxeItem;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;

public class PoltergeistItem extends SkilledAxeItem implements CSGeoItem {
   public PoltergeistItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
      super(tier, attackDamage, attackSpeed, properties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "poltergeist";
   }

   @Override
   public String texture(ItemStack stack) {
      CompoundTag data = StackTagUtil.elementOrNull(stack, "csExtras");
      return data != null && data.getBoolean("cs.isImpactLarge") ? "poltergeist_haunted" : "poltergeist";
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public int getSkillsAmount() {
      return 2;
   }

   @Override
   public int getPassiveAmount() {
      return 1;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int useDuration) {
      return ImmutableList.of(new PoltergeistCosmicSteelAttack(player, stack), new PoltergeistBarrierCallAttack(player, stack));
   }

   public boolean hurtEnemy(ItemStack itemStack, LivingEntity entity, LivingEntity source) {
      entity.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.DARKNESS, 60, 0));
      return super.hurtEnemy(itemStack, entity, source);
   }

   @Override
   public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int itemSlot, boolean isSelected) {
      super.inventoryTick(itemStack, level, entity, itemSlot, isSelected);
      CompoundTag data = StackTagUtil.element(itemStack, "csController");
      if (data.getBoolean("cs.hasAnimationBegun") && entity instanceof Player player) {
         player.addEffect(CSWeaponUtil.nonVisiblePotionEffect(MobEffects.DAMAGE_RESISTANCE, 2, 2));
      }
   }
}
