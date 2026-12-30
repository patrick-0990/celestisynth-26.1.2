package org.thecelestialworkshop.celestisynth.config.client;

import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public class CSClientConfig {
   public final ConfigValue<Boolean> visibilityOnFirstPerson;
   public final ConfigValue<Boolean> showLeftArmOnAnimate;
   public final ConfigValue<Boolean> showRightArmOnAnimate;
   public final ConfigValue<Boolean> showChantMessages;
   public final DoubleValue keresOpacity;

   public CSClientConfig(Builder builder) {
      builder.push("Client-side Configurations");
      this.visibilityOnFirstPerson = builder.comment("Should the weapon attack effects be visible on first person mode?").define("Is Visible?", true);
      this.showLeftArmOnAnimate = builder.comment("Defines if your left arm must be shown during the ability casting process.").define("Show Left Arm", false);
      this.showRightArmOnAnimate = builder.comment("Defines if your right arm must be shown during the ability casting process.")
         .define("Show Right Arm", false);
      this.showChantMessages = builder.comment("Should chant messages be displayed?").define("Enable Chant Messages", true);
      this.keresOpacity = builder.comment("How solid the Keres slash and rend visuals are. 1.0 is fully opaque, 0.0 is invisible.")
         .defineInRange("Keres Visual Opacity", 0.5, 0.0, 1.0);
      builder.pop();
   }
}
