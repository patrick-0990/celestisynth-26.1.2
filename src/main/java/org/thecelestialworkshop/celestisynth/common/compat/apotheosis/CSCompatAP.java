package org.thecelestialworkshop.celestisynth.common.compat.apotheosis;

import dev.shadowsoffire.apothic_attributes.api.ALObjects.Attributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;

public class CSCompatAP {
   public static float apothRainfallSerenityDrawSpeed(LivingEntity entity) {
      return !CSIntegrationManager.checkApothicAttributes() ? 0.0F : apothValue(Attributes.DRAW_SPEED, entity);
   }

   public static void installApothRainfallDamage(RainfallArrow rainfallArrow, LivingEntity pEntityLiving) {
      if (CSIntegrationManager.checkApothicAttributes()) {
         rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + apothValue(Attributes.PROT_SHRED, pEntityLiving));
         rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + apothValue(Attributes.PROT_PIERCE, pEntityLiving));
         rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + apothValue(Attributes.ARROW_VELOCITY, pEntityLiving));
         rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + apothValue(Attributes.ARROW_DAMAGE, pEntityLiving));
         if (pEntityLiving.getRandom().nextFloat() < apothValue(Attributes.CRIT_CHANCE, pEntityLiving)) {
            rainfallArrow.setBaseDamage(rainfallArrow.getBaseDamage() + apothValue(Attributes.CRIT_DAMAGE, pEntityLiving));
         }
      }
   }

   public static float apothValue(Holder<Attribute> attribute, LivingEntity entity) {
      return (float)entity.getAttributeValue(attribute);
   }
}
