package org.thecelestialworkshop.celestisynth.common.item.base;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSTickingItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.Lazy;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSDataPackableStatItem;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

public abstract class SkilledAxeItem extends AxeItem implements CSWeapon, CSDataPackableStatItem, CSTickingItem {
   public static final String ATTACK_INDEX_KEY = "cs.AttackIndex";
   private Lazy<ItemAttributeModifiers> attributeModMapLazy = Lazy.of(
      () -> {
         Builder builder = ItemAttributeModifiers.builder();
         builder.add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(Celestisynth.prefix("weapon_modifier"), this.getActualAttackDamage().getAsInt() - 1, Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         );
         builder.add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(Celestisynth.prefix("weapon_modifier"), this.getAttackSpeed().getAsDouble(), Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         );
         builder.add(
            Attributes.ATTACK_KNOCKBACK,
            new AttributeModifier(Celestisynth.prefix("weapon_modifier"), this.getAttackKnockback().getAsDouble(), Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         );
         if (this.getBlockReach() != null) {
            builder.add(
               Attributes.BLOCK_INTERACTION_RANGE,
               new AttributeModifier(Celestisynth.prefix("weapon_modifier"), this.getBlockReach().getAsDouble(), Operation.ADD_VALUE),
               EquipmentSlotGroup.MAINHAND
            );
         }

         if (this.getAttackReach() != null) {
            builder.add(
               Attributes.ENTITY_INTERACTION_RANGE,
               new AttributeModifier(Celestisynth.prefix("weapon_modifier"), this.getAttackReach().getAsDouble(), Operation.ADD_VALUE),
               EquipmentSlotGroup.MAINHAND
            );
         }

         return builder.build();
      }
   );

   public SkilledAxeItem(ToolMaterial material, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(material, attackDamageModifier, attackSpeedModifier, properties);
   }

   @Override
   public abstract ImmutableList<WeaponAttackInstance> getPossibleAttacks(Player var1, ItemStack var2, int var3);

   public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
      ItemStack heldStack = player.getItemInHand(interactionHand);
      CompoundTag data = StackTagUtil.element(heldStack, "csController");
      if (!player.getCooldowns().isOnCooldown(heldStack) && !data.getBooleanOr("cs.hasAnimationBegun", false)) {
         if (this.getUseDuration(heldStack, player) > 0) {
            player.startUsingItem(interactionHand);
            return InteractionResult.CONSUME;
         }

         int index = 0;

         for (UnmodifiableIterator var7 = this.getPossibleAttacks(player, heldStack, 0).iterator(); var7.hasNext(); index++) {
            WeaponAttackInstance attack = (WeaponAttackInstance)var7.next();
            if (attack.getCondition()) {
               data.putBoolean("cs.hasAnimationBegun", true);
               this.executeAnimation(level, attack.getAnimation(), attack, interactionHand);
               this.setAttackIndex(heldStack, index);
               attack.baseStart();
               player.getCooldowns().addCooldown(heldStack, attack.getCooldown());
               break;
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public boolean releaseUsing(ItemStack itemstack, @NotNull Level level, @NotNull LivingEntity entity, int i) {
      CompoundTag data = StackTagUtil.element(itemstack, "csController");
      int dur = this.getUseDuration(itemstack, entity) - i;
      if (entity instanceof Player player) {
         int index = 0;

         for (UnmodifiableIterator var9 = this.getPossibleAttacks(player, itemstack, dur).iterator(); var9.hasNext(); index++) {
            WeaponAttackInstance attack = (WeaponAttackInstance)var9.next();
            if (attack.getCondition()) {
               data.putBoolean("cs.hasAnimationBegun", true);
               this.executeAnimation(
                  level, attack.getAnimation(), attack, entity.getOffhandItem() == itemstack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND
               );
               this.setAttackIndex(itemstack, index);
               attack.baseStart();
               player.getCooldowns().addCooldown(itemstack, attack.getCooldown());
               break;
            }
         }
      }

      return false;
   }

   @Override
   public void csInventoryTick(ItemStack itemStack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
      CompoundTag data = StackTagUtil.element(itemStack, "csController");
      if (entity instanceof Player player && data.getBooleanOr("cs.hasAnimationBegun", false)) {
         int animationTimer = data.getIntOr("cs.animationTimer", 0);
         data.putInt("cs.animationTimer", animationTimer + 1);
         int index = 0;

         for (UnmodifiableIterator var10 = this.getPossibleAttacks(player, itemStack, 0).iterator(); var10.hasNext(); index++) {
            WeaponAttackInstance attack = (WeaponAttackInstance)var10.next();
            if (this.getAttackIndex(itemStack) == index) {
               attack.baseTickSkill();
            }
         }
      }
   }

   public int getAttackIndex(ItemStack stack) {
      return this.attackController(stack).getIntOr("cs.AttackIndex", 0);
   }

   public void setAttackIndex(ItemStack stack, int value) {
      this.attackController(stack).putInt("cs.AttackIndex", value);
   }

   @Override
   public IntSupplier getActualAttackDamage() {
      return null;
   }

   @Override
   public DoubleSupplier getAttackSpeed() {
      return null;
   }

   @Override
   public DoubleSupplier getAttackKnockback() {
      return null;
   }

   @Override
   public DoubleSupplier getAttackReach() {
      return null;
   }

   @Override
   public DoubleSupplier getBlockReach() {
      return null;
   }

   @Override
   public Lazy<ItemAttributeModifiers> getAttributes() {
      return this.attributeModMapLazy;
   }

   @Override
   public void setAttributes(Lazy<ItemAttributeModifiers> attributes) {
      this.attributeModMapLazy = attributes;
   }
}
