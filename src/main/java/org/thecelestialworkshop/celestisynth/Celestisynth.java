package org.thecelestialworkshop.celestisynth;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags;
import org.thecelestialworkshop.celestisynth.manager.CSModManager;

@Mod("celestisynth")
public class Celestisynth {
   public static final String MODID = "celestisynth";
   public static final Logger LOGGER = LogUtils.getLogger();

   public Celestisynth(IEventBus modEventBus, ModContainer container) {
      CSTags.init();
      CSModManager.registerAll(modEventBus, NeoForge.EVENT_BUS, container);
   }

   public static ResourceLocation prefix(String path) {
      return ResourceLocation.fromNamespaceAndPath("celestisynth", path.toLowerCase(Locale.ROOT));
   }
}
