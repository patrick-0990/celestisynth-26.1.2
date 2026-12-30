package org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Color;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.AbilityComponent.Data;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.AbilityComponent.Side;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;
import org.thecelestialworkshop.celestisynth.common.registry.CSRarityTypes;
import org.thecelestialworkshop.celestisynth.util.ExtraUtil;

public class CSTooltipRenderer {
   public static final ResourceLocation TOOLTIP_EXTRAS = Celestisynth.prefix("textures/gui/tooltip_extras.png");
   public static int menu;
   public static int scroll;

   public static void manageCelestialTooltips(GatherComponents event) {
      ItemStack stack = event.getItemStack();
      String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
      List<Either<FormattedText, TooltipComponent>> elementsToAdd = new ArrayList();
      Style tierColor = Style.EMPTY.withColor(ExtraUtil.getCelestialColor(scroll * 4).argbInt());
      Style navigationNoticeColor = Style.EMPTY.withColor(9884672);
      if (!stack.isEmpty() && StarlitFactoryBlockEntity.getFuelMap().containsKey(stack.getItem())) {
         elementsToAdd.add(
            Either.left(
               Component.translatable("item.celestisynth.starlit_fuel_amount", new Object[]{StarlitFactoryBlockEntity.getFuelMap().get(stack.getItem())})
                  .withStyle(tierColor)
                  .withStyle(Style.EMPTY.withColor(4965839))
            )
         );
      }

      if (!stack.isEmpty() && stack.getItem() instanceof CSWeapon cs) {
         Component empty = Component.literal(" ");
         elementsToAdd.add(Either.left(Component.translatable("item.celestisynth.celestial_tier").withStyle(tierColor)));
         elementsToAdd.add(Either.left(Component.translatable("item.celestisynth.shift_notice").withStyle(navigationNoticeColor)));
         elementsToAdd.add(Either.left(empty));
         elementsToAdd.add(Either.right(new CSTooltipRenderer.MenuData(menu % 2)));
         elementsToAdd.add(Either.left(Component.translatable("item.celestisynth.scroll_notice").withStyle(navigationNoticeColor)));
         elementsToAdd.add(Either.left(empty));
         if (menu % 2 == 0) {
            if (cs.getPassiveAmount() > 0) {
               int highlightedIndex = Math.abs(scroll % cs.getPassiveAmount());
               elementsToAdd.add(Either.right(new Data(name, cs.getPassiveAmount(), highlightedIndex + 1, Side.PASSIVE)));
            }
         } else if (menu % 2 == 1 && cs.getSkillsAmount() > 0) {
            int highlightedIndex = Math.abs(scroll % cs.getSkillsAmount());
            elementsToAdd.add(Either.right(new Data(name, cs.getSkillsAmount(), highlightedIndex + 1, Side.SKILL)));
         }
      }

      ListIterator<Either<FormattedText, TooltipComponent>> iterator = elementsToAdd.listIterator(elementsToAdd.size());

      while (iterator.hasPrevious()) {
         elements.add(1, (Either)iterator.previous());
      }
   }

   public static void manageTooltipScrolling(double delta) {
      if (delta < 0.0) {
         scroll = scroll + 1 == Integer.MAX_VALUE ? 0 : scroll + 1;
      }

      if (delta > 0.0) {
         scroll = scroll - 1 == 0 ? Integer.MAX_VALUE : scroll - 1;
      }
   }

   public static void manageKeyPress(double keyCode) {
      if (keyCode == 340.0 || keyCode == 341.0) {
         menu = menu + 1 == Integer.MAX_VALUE ? 0 : menu + 1;
      }
   }

   public static void manageTooltipColors(Color event) {
      int argb = -16777216;
      if (event.getItemStack().getRarity() == CSRarityTypes.celestial()) {
         event.setBackgroundStart(argb + 2);
         event.setBackgroundEnd(argb + 63);
         event.setBorderStart(argb + 15382543);
         event.setBorderEnd(argb + 450225);
      }
   }

   public record BorderData() implements TooltipComponent {
   }

   public static class BorderRenderer implements ClientTooltipComponent {
      public int getHeight() {
         return 16;
      }

      public int getWidth(Font pFont) {
         return 320;
      }

      public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
         int width = pGuiGraphics.guiWidth() / 16 / 3;
         int positionHeight = this.getHeight() / 4;

         for (int i = 0; i < width; i++) {
            if (i == 0) {
               pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX, pY + positionHeight, 0, 0, 16, 5);
            } else if (i == width - 1) {
               pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + i * 16, pY + positionHeight, 32, 0, 16, 5);
            } else {
               pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + i * 16, pY + positionHeight, 16, 0, 16, 5);
            }
         }
      }
   }

   public record MenuData(int tab) implements TooltipComponent {
   }

   public record MenuRenderer(int tab) implements ClientTooltipComponent {
      public int getHeight() {
         return 22;
      }

      public int getWidth(Font pFont) {
         return 40;
      }

      public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
         int moveToCenter = 0;
         int otherOffset = 60;
         if (this.tab == 0) {
            pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + moveToCenter, pY, 0, 5, 49, 10);
         } else {
            pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + moveToCenter, pY, 49, 5, 49, 10);
         }

         if (this.tab == 1) {
            pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + moveToCenter + otherOffset, pY, 0, 16, 41, 11);
         } else {
            pGuiGraphics.blit(CSTooltipRenderer.TOOLTIP_EXTRAS, pX + moveToCenter + otherOffset, pY, 41, 16, 41, 11);
         }
      }
   }
}
