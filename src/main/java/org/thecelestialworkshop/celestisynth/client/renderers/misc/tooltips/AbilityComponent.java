package org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips;

import com.mojang.math.Axis;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.joml.Matrix4f;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;
import software.bernie.geckolib.util.Color;

public class AbilityComponent {
   public record Data(String itemName, int totalAbilityAmount, int highlightedAbilityIndex, AbilityComponent.Side side) implements TooltipComponent {
   }

   public record Renderer(AbilityComponent.Data data) implements ClientTooltipComponent {
      public static final int DESC_WRAP_WIDTH = 320;
      public static final int ICON_HEIGHT = 16;
      public static final int ICON_OFFSETED_HEIGHT = 24;

      public int getHeight() {
         return this.descriptionWordWrapHeight() + this.getConditionHeight() + 24 + 13;
      }

      public int getWidth(Font pFont) {
         return 256;
      }

      public void renderText(Font pFont, int pMouseX, int pMouseY, Matrix4f pMatrix, BufferSource pBufferSource) {
         Matrix4f copyMatrix = new Matrix4f(pMatrix);
         copyMatrix.translate(pMouseX, pMouseY, 0.0F);
         copyMatrix.scale(0.8F);
         copyMatrix.translate(-pMouseX, -pMouseY, 0.0F);
         if (this.data.side() == AbilityComponent.Side.SKILL) {
            pFont.drawInBatch(this.highlightedCondition(), pMouseX, pMouseY + 24 + 4, -1, true, copyMatrix, pBufferSource, DisplayMode.NORMAL, 0, 15728880);
         }

         pFont.drawInBatch(
            this.highlightedName(), pMouseX, pMouseY + this.getConditionHeight() + 24, -1, true, pMatrix, pBufferSource, DisplayMode.NORMAL, 0, 15728880
         );
         this.drawWordWrap(pFont, this.highlightedDescription(), pMouseX, pMouseY + this.getConditionHeight() + 24 + 10, 320, -1, pMatrix, pBufferSource);
      }

      public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
         int order = 0;

         for (int i = 1; i < this.data.totalAbilityAmount() + 1; i++) {
            if (i != this.data.highlightedAbilityIndex()) {
               pGuiGraphics.setColor(0.25F, 0.25F, 0.25F, 1.0F);
            }

            pGuiGraphics.pose().pushPose();
            pGuiGraphics.pose().translate(pX + order, pY, 0.0F);
            pGuiGraphics.pose().scale(0.65F, 0.65F, 0.65F);
            if (i == this.data.highlightedAbilityIndex()) {
               int tickCount = Minecraft.getInstance().player.tickCount;
               pGuiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(Mth.sin(tickCount * 0.075F) * 2.0F));
            }

            pGuiGraphics.pose().translate(-pX + order, -pY, 0.0F);
            ResourceLocation icon = Celestisynth.prefix(
               "textures/abilityicon/" + this.data.side().getAsText() + "/" + this.data.itemName() + "_" + this.data.side().getAsText() + "_icon_" + i + ".png"
            );
            ResourceLocation substituteIcon = Celestisynth.prefix("textures/abilityicon/default_ability_icon.png");
            pGuiGraphics.blit(this.checkIcon(icon) ? icon : substituteIcon, pX + order, pY - 4, 0.0F, 0.0F, 32, 32, 32, 32);
            pGuiGraphics.pose().popPose();
            pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            order += 12;
         }

         pGuiGraphics.fill(
            pX - 10,
            pY + 24 - 3,
            pX + this.getWidth(pFont) + 10,
            pY + this.getConditionHeight() + 24 + this.descriptionWordWrapHeight() + 9,
            Color.BLACK.argbInt()
         );
         pGuiGraphics.renderOutline(
            pX - 10, pY + 24 - 4, this.getWidth(pFont) + 20, this.getConditionHeight() + this.descriptionWordWrapHeight() + 13, Color.WHITE.argbInt()
         );
      }

      public boolean checkIcon(ResourceLocation icon) {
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
