package org.thecelestialworkshop.celestisynth.api.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.function.Consumer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSAttributes;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

/**
 * Armor piece with Celestisynth set bonuses. {@code ArmorItem} was removed in 1.21.5: armor is a plain
 * item configured through {@link Item.Properties#humanoidArmor}.
 */
public class CSArmorItem extends Item implements CSWeaponUtil {
   private final ArmorMaterial material;
   private final ArmorType type;

   public CSArmorItem(ArmorMaterial material, ArmorType type, Properties properties) {
      super(withExtraAttributes(properties.humanoidArmor(material, type), material, type));
      this.material = material;
      this.type = type;
   }

   public ArmorMaterial getMaterial() {
      return this.material;
   }

   public ArmorType getType() {
      return this.type;
   }

   private static Properties withExtraAttributes(Properties properties, ArmorMaterial material, ArmorType type) {
      return properties.attributes(modifiedAttributes(material.createAttributes(type), material, type));
   }

   public static void createExtraAttributes(Builder additional, EquipmentSlotGroup group, ArmorMaterial material) {
      if (CSArmorMaterials.isMaterial(material, CSArmorMaterials.SOLAR_CRYSTAL)) {
         additional.add(
            CSAttributes.CELESTIAL_DAMAGE, new AttributeModifier(Celestisynth.prefix("armor_celestial_damage"), 0.05, Operation.ADD_MULTIPLIED_BASE), group
         );
         additional.add(
            CSAttributes.CELESTIAL_DAMAGE_REDUCTION,
            new AttributeModifier(Celestisynth.prefix("armor_celestial_damage_reduction"), 0.025, Operation.ADD_MULTIPLIED_BASE),
            group
         );
      }

      if (CSArmorMaterials.isMaterial(material, CSArmorMaterials.LUNAR_STONE)) {
         additional.add(
            CSAttributes.CELESTIAL_DAMAGE, new AttributeModifier(Celestisynth.prefix("armor_celestial_damage"), 0.025, Operation.ADD_MULTIPLIED_BASE), group
         );
         additional.add(
            CSAttributes.CELESTIAL_DAMAGE_REDUCTION,
            new AttributeModifier(Celestisynth.prefix("armor_celestial_damage_reduction"), 0.05, Operation.ADD_MULTIPLIED_BASE),
            group
         );
      }
   }

   public static void hurtWearer(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      int solarCount = getSameArmorCount(entity, CSArmorMaterials.SOLAR_CRYSTAL);
      if (solarCount > 0) {
         CSEffectEntity.createInstance(entity, entity, (CSVisualType)CSVisualTypes.SOLAR_EXPLOSION.get(), 0.0, 0.75, 0.0);
         entity.level().playSound(null, entity, (SoundEvent)CSSoundEvents.SWORD_SWING_FIRE.get(), SoundSource.PLAYERS, 0.2F, 1.0F);

         for (int i = 0; i < 22.5; i++) {
            Vec3 delta = new Vec3(0.0, 0.0, 0.0).add(Mth.sin(i), 0.0, Mth.cos(i)).scale(0.25);
            ParticleUtil.sendParticle(entity.level(), (SimpleParticleType)CSParticleTypes.SOLARIS_FLAME.get(), entity.position().add(0.0, 1.5, 0.0), delta);
         }

         for (LivingEntity targets : entity.level()
            .getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(2.0, 0.0, 2.0))
            .stream()
            .filter(en -> en != entity)
            .toList()) {
            targets.hurt(entity.damageSources().onFire(), solarCount * 1.2F);
            targets.igniteForSeconds(1 + solarCount);
         }
      }

      int lunarCount = getSameArmorCount(entity, CSArmorMaterials.LUNAR_STONE);
      if (lunarCount > 0 && entity.getRandom().nextInt(6) == 0) {
         entity.level().playSound(null, entity, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5F, 1.0F);

         for (int i = 0; i < 22.5; i++) {
            Vec3 delta = new Vec3(0.0, 0.0, 0.0).add(Mth.sin(i), 0.0, Mth.cos(i)).scale(0.25);
            ParticleUtil.sendParticle(entity.level(), ParticleTypes.ENCHANT, entity.position().add(0.0, 1.5, 0.0), delta);
         }

         event.setAmount(event.getAmount() - lunarCount * 1.5F);
      }
   }

   @Override
   public void appendHoverText(ItemStack pStack, TooltipContext pContext, TooltipDisplay display, Consumer<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
      super.appendHoverText(pStack, pContext, display, pTooltipComponents, pIsAdvanced);
      if (CSArmorMaterials.isMaterial(this.material, CSArmorMaterials.SOLAR_CRYSTAL)) {
         pTooltipComponents.accept(
            Component.translatable("item.celestisynth.solar_crystal_armor_bonus").withStyle(new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.GRAY})
         );
      }

      if (CSArmorMaterials.isMaterial(this.material, CSArmorMaterials.LUNAR_STONE)) {
         pTooltipComponents.accept(
            Component.translatable("item.celestisynth.lunar_stone_armor_bonus").withStyle(new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.GRAY})
         );
      }
   }

   public static int getSameArmorCount(LivingEntity wearer, ArmorMaterial armorMaterial) {
      int i = 0;

      for (EquipmentSlot slot : EquipmentSlot.VALUES) {
         if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
            && wearer.getItemBySlot(slot).getItem() instanceof CSArmorItem armor
            && armor.getMaterial() == armorMaterial) {
            i++;
         }
      }

      return i;
   }

   public static ItemAttributeModifiers modifiedAttributes(ItemAttributeModifiers base, ArmorMaterial material, ArmorType type) {
      Builder additional = ItemAttributeModifiers.builder();
      EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());

      for (Entry entry : base.modifiers()) {
         additional.add(entry.attribute(), entry.modifier(), entry.slot());
      }

      createExtraAttributes(additional, group, material);
      // TODO(integration): Iron's Spells armor attributes (ISSArmorUtil).

      return additional.build();
   }
}
