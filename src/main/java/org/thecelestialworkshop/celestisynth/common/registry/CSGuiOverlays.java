package org.thecelestialworkshop.celestisynth.common.registry;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;

public class CSGuiOverlays {
   public static final ObjectArrayList<String> WHITELISTED_OVERLAY_FRAMES = (ObjectArrayList<String>)Util.make(new ObjectArrayList(), whitelist -> {
      whitelist.add("keres_carnage_0");
      whitelist.add("keres_carnage_1");
      whitelist.add("keres_carnage_2");
   });
   public static final GuiLayer KERES_CARNAGE_INCARNATE_OVERLAY = (guiGraphics, deltaTracker) -> {
      if (Minecraft.getInstance().player instanceof PlayerMixinSupport mixinPlayer
         && !Minecraft.getInstance().isPaused()
         && mixinPlayer.getTexturePulseMark() < 20
         && !mixinPlayer.getTexturePulseImage().isEmpty()) {
         int screenWidth = guiGraphics.guiWidth();
         int screenHeight = guiGraphics.guiHeight();
         float lerp = Mth.lerp(mixinPlayer.getTexturePulseMark() / 20.0F, 0.5F, 0.0F);
         Identifier location = Celestisynth.prefix("textures/misc/" + mixinPlayer.getTexturePulseImage() + ".png");
         if (WHITELISTED_OVERLAY_FRAMES.contains(mixinPlayer.getTexturePulseImage())) {
            renderStandardTextureOverlay(
               guiGraphics, Identifier.withDefaultNamespace("textures/misc/vignette.png"), 0.0F, 0.0F, 0.0F, lerp * 0.5F, screenWidth, screenHeight
            );
         }

         renderStandardTextureOverlay(guiGraphics, location, 1.0F, 0.0F, 0.1F, lerp, screenWidth, screenHeight);
      }
   };

   public static void renderStandardTextureOverlay(
      GuiGraphicsExtractor guiGraphics, Identifier texLoc, float r, float g, float b, float texAlpha, int screenWidth, int screenHeight
   ) {
      guiGraphics.blit(
         RenderPipelines.GUI_TEXTURED, texLoc, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, screenWidth, screenHeight, ARGB.colorFromFloat(texAlpha, r, g, b)
      );
   }
}
