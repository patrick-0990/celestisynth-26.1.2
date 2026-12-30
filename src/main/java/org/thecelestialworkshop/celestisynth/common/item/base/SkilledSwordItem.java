package org.thecelestialworkshop.celestisynth.common.item.base;

import com.google.common.collect.ImmutableList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSTickingItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

/**
 * Base for the sword-like weapons. {@code SwordItem} was removed in 1.21.5: sword behaviour (attributes,
 * tool rules, durability per hit) now comes from {@link Item.Properties#sword}.
 */
public abstract class SkilledSwordItem extends Item implements CSWeapon, CSTickingItem {
   public static final String ATTACK_INDEX_KEY = "cs.AttackIndex";

   public SkilledSwordItem(ToolMaterial material, int attackDamageModifier, float attackSpeedModifier, Item.Properties properties) {
      super(properties.sword(material, attackDamageModifier, attackSpeedModifier));
   }

   @Override
   public abstract ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player player, ItemStack stack, int useDuration);

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
      ItemStack heldStack = player.getItemInHand(interactionHand);
      CompoundTag data = StackTagUtil.element(heldStack, "csController");
      if (!player.getCooldowns().isOnCooldown(heldStack) && !data.getBooleanOr("cs.hasAnimationBegun", false)) {
         if (this.getUseDuration(heldStack, player) > 0) {
            player.startUsingItem(interactionHand);
            this.startUsing(level, player, interactionHand);
            return InteractionResult.CONSUME;
         }

         int index = 0;
         for (WeaponAttackInstance attack : this.getPossibleAttacks(player, heldStack, 0)) {
            if (attack.getCondition()) {
               data.putBoolean("cs.hasAnimationBegun", true);
               this.executeAnimation(level, attack.getAnimation(), attack, interactionHand);
               this.setAttackIndex(heldStack, index);
               attack.baseStart();
               player.getCooldowns().addCooldown(heldStack, attack.getCooldown());
               break;
            }
            index++;
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void startUsing(Level level, Player player, InteractionHand interactionHand) {
   }

   @Override
   public boolean releaseUsing(ItemStack itemstack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
      CompoundTag data = StackTagUtil.element(itemstack, "csController");
      int dur = this.getUseDuration(itemstack, entity) - timeLeft;
      if (entity instanceof Player player) {
         int index = 0;
         for (WeaponAttackInstance attack : this.getPossibleAttacks(player, itemstack, dur)) {
            if (attack.getCondition()) {
               data.putBoolean("cs.hasAnimationBegun", true);
               this.executeAnimation(
                  level, attack.getAnimation(), attack, entity.getOffhandItem() == itemstack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND
               );
               this.setAttackIndex(itemstack, index);
               attack.startUsing();
               player.getCooldowns().addCooldown(itemstack, attack.getCooldown());
               break;
            }
            index++;
         }
      }

      return false;
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
      CompoundTag data = StackTagUtil.element(itemStack, "csController");
      if (entity instanceof Player player && data.getBooleanOr("cs.hasAnimationBegun", false)) {
         boolean held = player.getMainHandItem() == itemStack || player.getOffhandItem() == itemStack;
         int index = 0;
         for (WeaponAttackInstance attack : this.getPossibleAttacks(player, itemStack, 0)) {
            if (this.getAttackIndex(itemStack) == index) {
               if (held) {
                  int animationTimer = data.getIntOr("cs.animationTimer", 0);
                  data.putInt("cs.animationTimer", animationTimer + 1);
                  attack.baseTickSkill();
               } else {
                  attack.baseStop();
               }
            }
            index++;
         }
      }
   }

   public int getAttackIndex(ItemStack stack) {
      return this.attackController(stack).getIntOr("cs.AttackIndex", 0);
   }

   public void setAttackIndex(ItemStack stack, int value) {
      this.attackController(stack).putInt("cs.AttackIndex", value);
   }
}
