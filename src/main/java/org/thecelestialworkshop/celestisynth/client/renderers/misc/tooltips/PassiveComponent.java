package org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.joml.Matrix4f;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;
import software.bernie.geckolib.util.Color;

public class PassiveComponent {
   public record Data(String itemName, int totalPassiveAmount, int highlightedPassiveIndex) implements TooltipComponent {
   }

   public record Renderer(PassiveComponent.Data data) implements ClientTooltipComponent {
      public static final int DESC_WRAP_WIDTH = 320;
      public static final int ICON_HEIGHT = 16;
      public static final int ICON_OFFSETED_HEIGHT = 24;

      public int getHeight() {
         return this.descriptionWordWrapHeight() + 24 + 20;
      }

      public int getWidth(Font pFont) {
         return 256;
      }

      public void renderText(Font pFont, int pMouseX, int pMouseY, Matrix4f pMatrix, BufferSource pBufferSource) {
         Matrix4f copyMatrix = new Matrix4f(pMatrix);
         copyMatrix.translate(pMouseX, pMouseY, 0.0F);
         copyMatrix.scale(0.8F);
         copyMatrix.translate(-pMouseX, -pMouseY, 0.0F);
         pFont.drawInBatch(this.highlightedName(), pMouseX, pMouseY + 24, -1, true, pMatrix, pBufferSource, DisplayMode.NORMAL, 0, 15728880);
         this.drawWordWrap(pFont, this.highlightedDescription(), pMouseX, pMouseY + 24 + 10, 320, -1, pMatrix, pBufferSource);
      }

      public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
         int order = 0;

         for (int i = 1; i < this.data.totalPassiveAmount() + 1; i++) {
            if (i != this.data.highlightedPassiveIndex()) {
               pGuiGraphics.setColor(0.25F, 0.25F, 0.25F, 1.0F);
            }

            pGuiGraphics.pose().pushPose();
            pGuiGraphics.pose().translate(pX + order, pY, 0.0F);
            pGuiGraphics.pose().scale(0.65F, 0.65F, 0.65F);
            pGuiGraphics.pose().translate(-pX + order, -pY, 0.0F);
            pGuiGraphics.blit(
               Celestisynth.prefix("textures/passiveicon/" + this.data.itemName() + "_passive_icon_" + i + ".png"),
               pX + order,
               pY - 4,
               0.0F,
               0.0F,
               32,
               32,
               32,
               32
            );
            pGuiGraphics.pose().popPose();
            pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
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

      public void drawWordWrap(Font pFont, FormattedText pText, int pX, int pY, int pLineWidth, int pColor, Matrix4f pMatrix, BufferSource pBufferSource) {
         for (FormattedCharSequence formattedcharsequence : pFont.split(pText, pLineWidth)) {
            Matrix4f copyMatrix = new Matrix4f(pMatrix);
            copyMatrix.translate(pX, pY, 0.0F);
            copyMatrix.scale(0.8F);
            copyMatrix.translate(-pX, -pY, 0.0F);
            pFont.drawInBatch(formattedcharsequence, pX, pY, pColor, true, copyMatrix, pBufferSource, DisplayMode.NORMAL, 0, 15728880);
            pY += 9;
         }
      }
   }
}
