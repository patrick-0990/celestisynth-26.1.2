package org.thecelestialworkshop.celestisynth.config.common;

import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import org.apache.commons.lang3.StringUtils;

public class CSCommonConfig {
   public final BooleanValue keresCarnageIncarnateGriefing;

   public CSCommonConfig(Builder builder) {
      builder.push("Weapon Config");
      builder.push("Keres");
      this.keresCarnageIncarnateGriefing = builder.comment("Should Keres' Carnage Incarnate skill be able to grief blocks?")
         .define("Carnage Incarnate Griefing", true);
      builder.pop();
      builder.pop();
   }

   public DoubleValue skillDamage(Builder builder, String weapon, String skillName, Double dmg) {
      return builder.comment("Define how much damage does the " + StringUtils.capitalize(weapon) + " deal in a specified attack skill.")
         .defineInRange("Damage: " + skillName, dmg, 0.0, 1000.0);
   }

   public IntValue skillCooldown(Builder builder, String weapon, String skillName, int cooldown) {
      return builder.comment(
            "Define the duration of the cooldown provided by the " + StringUtils.capitalize(weapon) + " in a particular attack skill, measured in ticks."
         )
         .defineInRange("Cooldown: " + skillName, cooldown, 0, 1000);
   }

   public IntValue baseDamage(Builder builder, String weapon, int dmg) {
      return builder.comment("Define the base attack damage of the " + StringUtils.capitalize(weapon) + ".")
         .defineInRange("Base Damage: " + StringUtils.capitalize(weapon), dmg, 0, 1000);
   }
}
