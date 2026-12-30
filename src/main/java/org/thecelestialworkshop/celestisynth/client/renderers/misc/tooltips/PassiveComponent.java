package org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;
import org.thecelestialworkshop.celestisynth.util.Color;

public class PassiveComponent {
   public record Data(String itemName, int totalPassiveAmount, int highlightedPassiveIndex) implements TooltipComponent {
   }

   public record Renderer(PassiveComponent.Data data) implements ClientTooltipComponent {
      public static final int DESC_WRAP_WIDTH = 320;
      public static final int ICON_HEIGHT = 16;
      public static final int ICON_OFFSETED_HEIGHT = 24;
      // Was GuiGraphics#setColor(0.25, 0.25, 0.25, 1) around the blit; the tint is now a blit argument.
      private static final int DIMMED = ARGB.colorFromFloat(1.0F, 0.25F, 0.25F, 0.25F);

      @Override
      public int getHeight(Font pFont) {
         return this.descriptionWordWrapHeight() + 24 + 20;
      }

      @Override
      public int getWidth(Font pFont) {
         return 256;
      }

      @Override
      public void extractText(GuiGraphicsExtractor pGuiGraphics, Font pFont, int pMouseX, int pMouseY) {
         pGuiGraphics.text(pFont, this.highlightedName(), pMouseX, pMouseY + 24, -1, true);
         this.drawWordWrap(pGuiGraphics, pFont, this.highlightedDescription(), pMouseX, pMouseY + 24 + 10, 320, -1);
      }

      @Override
      public void extractImage(Font pFont, int pX, int pY, int pWidth, int pHeight, GuiGraphicsExtractor pGuiGraphics) {
         int order = 0;

         for (int i = 1; i < this.data.totalPassiveAmount() + 1; i++) {
            int tint = -1;
            if (i != this.data.highlightedPassiveIndex()) {
               tint = DIMMED;
            }

            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate(pX + order, pY);
            pGuiGraphics.pose().scale(0.65F, 0.65F);
            pGuiGraphics.pose().translate(-pX + order, -pY);
            Identifier icon = Celestisynth.prefix("textures/passiveicon/" + this.data.itemName() + "_passive_icon_" + i + ".png");
            pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, icon, pX + order, pY - 4, 0.0F, 0.0F, 32, 32, 32, 32, tint);
            pGuiGraphics.pose().popMatrix();
            order += 12;
         }

         pGuiGraphics.fill(pX - 10, pY + 24 - 3, pX + this.getWidth(pFont) + 10, pY + 24 + this.descriptionWordWrapHeight() + 9, Color.BLACK.argbInt());
      }

      public Component highlightedName() {
         int tickCount = (int)(Minecraft.getInstance().player.tickCount * 0.5);
         return Component.translatable("item.celestisynth." + this.data.itemName() + ".passive_" + this.data.highlightedPassiveIndex())
            .withStyle(Style.EMPTY.withColor(ExtraUtil.getCelestialColor(tickCount).argbInt()));
      }

      public Component highlightedDescription() {
         return Component.translatable("item.celestisynth." + this.data.itemName() + ".desc_" + this.data.highlightedPassiveIndex())
            .withStyle(Style.EMPTY.withColor(Color.GRAY.argbInt()));
      }

      public int descriptionWordWrapHeight() {
         return Minecraft.getInstance().font.wordWrapHeight(this.highlightedDescription(), 320);
      }

      /** Draws each wrapped line at 80% scale around its own start, as before. */
      public void drawWordWrap(GuiGraphicsExtractor pGuiGraphics, Font pFont, FormattedText pText, int pX, int pY, int pLineWidth, int pColor) {
         for (FormattedCharSequence formattedcharsequence : pFont.split(pText, pLineWidth)) {
            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate(pX, pY);
            pGuiGraphics.pose().scale(0.8F);
            pGuiGraphics.pose().translate(-pX, -pY);
            pGuiGraphics.text(pFont, formattedcharsequence, pX, pY, pColor, true);
            pGuiGraphics.pose().popMatrix();
            pY += 9;
         }
      }
   }
}
