package org.thecelestialworkshop.celestisynth.manager;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import org.apache.commons.lang3.tuple.Pair;
import org.thecelestialworkshop.celestisynth.config.client.CSClientConfig;
import org.thecelestialworkshop.celestisynth.config.common.CSCommonConfig;

public final class CSConfigManager {
   public static final ModConfigSpec COMMON_SPEC;
   public static final CSCommonConfig COMMON;
   public static final ModConfigSpec CLIENT_SPEC;
   public static final CSClientConfig CLIENT;

   public static void registerConfigs(ModContainer container) {
      container.registerConfig(Type.CLIENT, CLIENT_SPEC, "celestisynth/celestisynth-client.toml");
      container.registerConfig(Type.COMMON, COMMON_SPEC, "celestisynth/celestisynth-common.toml");
   }

   static {
      Pair<CSCommonConfig, ModConfigSpec> commonSpecPair = new Builder().configure(CSCommonConfig::new);
      Pair<CSClientConfig, ModConfigSpec> clientSpecPair = new Builder().configure(CSClientConfig::new);
      COMMON_SPEC = (ModConfigSpec)commonSpecPair.getRight();
      COMMON = (CSCommonConfig)commonSpecPair.getLeft();
      CLIENT_SPEC = (ModConfigSpec)clientSpecPair.getRight();
      CLIENT = (CSClientConfig)clientSpecPair.getLeft();
   }
}
