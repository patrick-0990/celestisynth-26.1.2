package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import org.thecelestialworkshop.celestisynth.util.Color;

public class CSGuiRenderer {
   public RenderGuiEvent event;
   public GuiGraphicsExtractor gui;
   public Font font;

   public CSGuiRenderer(RenderGuiEvent event) {
      this.event = event;
      this.gui = event.getGuiGraphics();
      this.font = Minecraft.getInstance().font;
   }

   public int getWidth() {
      return this.gui.guiWidth();
   }

   public int getHeight() {
      return this.gui.guiHeight();
   }

   public void renderGuiAdditions() {
   }

   public void renderGuiAdditionsPre() {
   }

   public void renderGuiAdditionsPost() {
      if (Minecraft.getInstance().player instanceof PlayerMixinSupport mixinPlayer && !Minecraft.getInstance().isPaused()) {
         int pointerX = this.getWidth() / 2;
         int pointerY = this.getHeight() / 2;
         if ((Boolean)CSConfigManager.CLIENT.showChantMessages.get() && mixinPlayer.getChantMark() < 20 && !mixinPlayer.getChantMessage().isEmpty()) {
            Component text = Component.translatable(mixinPlayer.getChantMessage());
            int textLength = this.font.width(text.getVisualOrderText());
            int lerp = (int)Mth.lerp(mixinPlayer.getChantMark() / 20.0F, 255.0F, 0.0F);
            Color base = new Color(mixinPlayer.getChantColor());
            Color pulse = Color.ofRGBA(base.getRed(), base.getGreen(), base.getBlue(), Mth.clamp(lerp, 0, 255));
            Color modifiedPulse = pulse.darker(5.0F);
            float txt = textLength / 2.0F;
            float xOffset = -(this.getWidth() / 8.0F) * 1.3F;
            float yOffset = -(this.getHeight() / 8.0F * 1.3F) + 7.5F;
            // The chant is drawn at 1.5x scale, as the 1.21.1 code did by scaling the GUI pose.
            this.gui.pose().pushMatrix();
            this.gui.pose().scale(1.5F);
            this.drawOutlined(
               text.getVisualOrderText(), (int)(pointerX + xOffset - txt), (int)(pointerY + yOffset), pulse.argbInt(), modifiedPulse.argbInt()
            );
            this.gui.pose().popMatrix();
         }
      }
   }

   /** GUI version of Font#drawInBatch8xOutline: the text in the outline color around each of the 8 neighbouring pixels. */
   private void drawOutlined(FormattedCharSequence text, int x, int y, int color, int outlineColor) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            if (dx != 0 || dy != 0) {
               this.gui.text(this.font, text, x + dx, y + dy, outlineColor, false);
            }
         }
      }

      this.gui.text(this.font, text, x, y, color, false);
   }
}
