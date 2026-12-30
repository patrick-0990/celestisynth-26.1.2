package org.thecelestialworkshop.celestisynth.common.item.weapons;

import com.google.common.collect.ImmutableList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.common.attack.aquaflora.AquafloraBlastOffAttack;
import org.thecelestialworkshop.celestisynth.common.attack.aquaflora.AquafloraFlowersAwayAttack;
import org.thecelestialworkshop.celestisynth.common.attack.aquaflora.AquafloraPetalPiercesAttack;
import org.thecelestialworkshop.celestisynth.common.attack.aquaflora.AquafloraSlashFrenzyAttack;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.item.base.SkilledSwordItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;

public class AquafloraItem extends SkilledSwordItem implements CSGeoItem {
   public AquafloraItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
      super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public String geoIdentifier() {
      return "aquaflora";
   }

   @Override
   public String model(ItemStack stack) {
      CompoundTag data = StackTagUtil.elementOrNull(stack, "csController");
      return data != null && data.getBoolean("cs.checkPassiveIfBlooming") ? "aquaflora_blooming" : "aquaflora";
   }

   @Override
   public String texture(ItemStack stack) {
      return this.model(stack);
   }

   @Override
   public GeoAnimatable cacheItem() {
      return this;
   }

   @Override
   public ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int useDuration) {
      return ImmutableList.of(
         new AquafloraPetalPiercesAttack(player, stack, useDuration),
         new AquafloraBlastOffAttack(player, stack, useDuration),
         new AquafloraSlashFrenzyAttack(player, stack, useDuration),
         new AquafloraFlowersAwayAttack(player, stack, useDuration)
      );
   }

   @Override
   public int getPassiveAmount() {
      return 1;
   }

   @Override
   public int getSkillsAmount() {
      return 4;
   }

   public boolean hurtEnemy(ItemStack pStack, LivingEntity pTarget, LivingEntity pAttacker) {
      if (pAttacker instanceof Player player && player.getMainHandItem().is(this) && player.getOffhandItem().is(this)) {
         if (player.getMainHandItem() == pStack) {
            CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.AQUAFLORA_SLICE.get(), 0.0, 1.75, 0.0);
         }

         if (player.getOffhandItem() == pStack) {
            CSEffectEntity.createInstance(player, null, (CSVisualType)CSVisualTypes.AQUAFLORA_SLICE_INVERTED.get(), 0.0, 1.75, 0.0);
         }
      }

      return super.hurtEnemy(pStack, pTarget, pAttacker);
   }

   @Override
   public void onPlayerHurt(LivingIncomingDamageEvent event, ItemStack stack) {
      if (this.attackController(stack).getBoolean("cs.atkOngoing")) {
         event.setAmount(event.getAmount() * 0.25F);
      }
   }
}
