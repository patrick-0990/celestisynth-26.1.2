package org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips;

import java.util.Optional;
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
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;
import org.thecelestialworkshop.celestisynth.util.Color;

public class AbilityComponent {
   public record Data(String itemName, int totalAbilityAmount, int highlightedAbilityIndex, AbilityComponent.Side side) implements TooltipComponent {
   }

   public record Renderer(AbilityComponent.Data data) implements ClientTooltipComponent {
      public static final int DESC_WRAP_WIDTH = 320;
      public static final int ICON_HEIGHT = 16;
      public static final int ICON_OFFSETED_HEIGHT = 24;
      // Was GuiGraphics#setColor(0.25, 0.25, 0.25, 1) around the blit; the tint is now a blit argument.
      private static final int DIMMED = ARGB.colorFromFloat(1.0F, 0.25F, 0.25F, 0.25F);

      @Override
      public int getHeight(Font pFont) {
         return this.descriptionWordWrapHeight() + this.getConditionHeight() + 24 + 13;
      }

      @Override
      public int getWidth(Font pFont) {
         return 256;
      }

      @Override
      public void extractText(GuiGraphicsExtractor pGuiGraphics, Font pFont, int pMouseX, int pMouseY) {
         if (this.data.side() == AbilityComponent.Side.SKILL) {
            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate(pMouseX, pMouseY);
            pGuiGraphics.pose().scale(0.8F, 0.8F);
            pGuiGraphics.pose().translate(-pMouseX, -pMouseY);
            pGuiGraphics.text(pFont, this.highlightedCondition(), pMouseX, pMouseY + 24 + 4, -1, true);
            pGuiGraphics.pose().popMatrix();
         }

         pGuiGraphics.text(pFont, this.highlightedName(), pMouseX, pMouseY + this.getConditionHeight() + 24, -1, true);
         this.drawWordWrap(pGuiGraphics, pFont, this.highlightedDescription(), pMouseX, pMouseY + this.getConditionHeight() + 24 + 10, 320, -1);
      }

      @Override
      public void extractImage(Font pFont, int pX, int pY, int pWidth, int pHeight, GuiGraphicsExtractor pGuiGraphics) {
         int order = 0;

         for (int i = 1; i < this.data.totalAbilityAmount() + 1; i++) {
            int tint = -1;
            if (i != this.data.highlightedAbilityIndex()) {
               tint = DIMMED;
            }

            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate(pX + order, pY);
            pGuiGraphics.pose().scale(0.65F, 0.65F);
            if (i == this.data.highlightedAbilityIndex()) {
               int tickCount = Minecraft.getInstance().player.tickCount;
               pGuiGraphics.pose().rotate(Mth.DEG_TO_RAD * (Mth.sin(tickCount * 0.075F) * 2.0F));
            }

            pGuiGraphics.pose().translate(-pX + order, -pY);
            Identifier icon = Celestisynth.prefix(
               "textures/abilityicon/" + this.data.side().getAsText() + "/" + this.data.itemName() + "_" + this.data.side().getAsText() + "_icon_" + i + ".png"
            );
            Identifier substituteIcon = Celestisynth.prefix("textures/abilityicon/default_ability_icon.png");
            pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, this.checkIcon(icon) ? icon : substituteIcon, pX + order, pY - 4, 0.0F, 0.0F, 32, 32, 32, 32, tint);
            pGuiGraphics.pose().popMatrix();
            order += 12;
         }

         pGuiGraphics.fill(
            pX - 10,
            pY + 24 - 3,
            pX + this.getWidth(pFont) + 10,
            pY + this.getConditionHeight() + 24 + this.descriptionWordWrapHeight() + 9,
            Color.BLACK.argbInt()
         );
         pGuiGraphics.outline(
            pX - 10, pY + 24 - 4, this.getWidth(pFont) + 20, this.getConditionHeight() + this.descriptionWordWrapHeight() + 13, Color.WHITE.argbInt()
         );
      }

      public boolean checkIcon(Identifier icon) {
         ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
         Optional<Resource> resource = resourceManager.getResource(icon);
         return resource.isPresent();
      }

      public int getConditionHeight() {
         return this.data.side() == AbilityComponent.Side.SKILL ? 7 : 0;
      }

      public Component highlightedName() {
         int tickCount = (int)(Minecraft.getInstance().player.tickCount * 0.5);
         return Component.translatable(
               "item.celestisynth." + this.data.itemName() + "." + this.data.side().getAsText() + "_" + this.data.highlightedAbilityIndex()
            )
            .withStyle(Style.EMPTY.withColor(ExtraUtil.getCelestialColor(tickCount).argbInt()));
      }

      public Component highlightedDescription() {
         String extension = this.data.side() == AbilityComponent.Side.PASSIVE ? ".passive_desc_" : ".desc_";
         return Component.translatable("item.celestisynth." + this.data.itemName() + extension + this.data.highlightedAbilityIndex())
            .withStyle(Style.EMPTY.withColor(Color.GRAY.argbInt()));
      }

      public Component highlightedCondition() {
         return Component.translatable("item.celestisynth." + this.data.itemName() + ".condition_" + this.data.highlightedAbilityIndex())
            .withStyle(Style.EMPTY.withItalic(true).withColor(Color.DARK_GRAY.argbInt()));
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

   public enum Side {
      SKILL("skill"),
      PASSIVE("passive");

      public final String asText;

      Side(String asText) {
         this.asText = asText;
      }

      public String getAsText() {
         return this.asText;
      }
   }
}
