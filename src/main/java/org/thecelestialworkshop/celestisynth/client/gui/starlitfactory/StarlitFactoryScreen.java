package org.thecelestialworkshop.celestisynth.client.gui.starlitfactory;

import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.util.Color;

public class StarlitFactoryScreen extends AbstractContainerScreen<StarlitFactoryMenu> {
   public static final Identifier FACTORY_GUI = Celestisynth.prefix("textures/gui/starlit_factory.png");
   private static final int TEXTURE_SIZE = 256;
   private final ArrayList<StarlitFactoryScreen.FactoryStar> stars = new ArrayList<>();
   private int usedProTip;

   public StarlitFactoryScreen(StarlitFactoryMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
      super(pMenu, pPlayerInventory, pTitle);
   }

   @Override
   protected void init() {
      super.init();
      this.usedProTip = Minecraft.getInstance().player.getRandom().nextInt(5);
   }

   /**
    * Background pass (1.21.1 drew it at the start of render): the dimmed or pulsing backdrop, then the stars and the
    * factory texture with the same slight wobble as the contents. NeoForge posts ScreenEvent.Render.Background itself.
    */
   @Override
   public void extractBackground(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      int forgeTime = this.menu.data.get(2);
      if (forgeTime > 0) {
         float motion = Mth.sin((float)(Minecraft.getInstance().player.tickCount * 0.2));
         Color color = Color.ofRGBA(0.0F, 0.0F, 0.1F + motion * 0.1F, 0.75F);
         pGuiGraphics.fillGradient(0, 0, this.width, this.height, color.argbInt(), color.darker(15.0F).argbInt());
      } else {
         this.extractTransparentBackground(pGuiGraphics);
      }

      this.pushWobble(pGuiGraphics);
      this.renderBg(pGuiGraphics, pPartialTick, pMouseX, pMouseY);
      pGuiGraphics.pose().popMatrix();
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      if (Minecraft.getInstance().player.tickCount % 200 == 0) {
         this.usedProTip = this.usedProTip >= 4 ? 0 : this.usedProTip + 1;
      }

      MutableComponent text = Component.translatable("tip.celestisynth.starlit_factory_" + this.usedProTip);
      int i = 0;

      for (FormattedCharSequence formattedcharsequence : this.font.split(text, 180)) {
         pGuiGraphics.centeredText(this.font, formattedcharsequence, this.leftPos + 89, this.topPos + 170 + i * 9, Color.WHITE.argbInt());
         i++;
      }

      this.pushWobble(pGuiGraphics);
      super.extractRenderState(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      pGuiGraphics.pose().popMatrix();

      assert this.minecraft.level != null;
      RandomSource random = this.minecraft.level.getRandom();
      if (random.nextInt(10) == 0) {
         int offset = random.nextInt(pGuiGraphics.guiWidth());
         this.stars.add(new StarlitFactoryScreen.FactoryStar(-50 + offset, -20, 0.5 + random.nextDouble(), 0.5 + random.nextDouble()));
      }
   }

   /** The whole interface rocks by up to one degree around the screen center. */
   private void pushWobble(GuiGraphicsExtractor pGuiGraphics) {
      assert Minecraft.getInstance().player != null;
      float xOff = this.width / 2.0F;
      float yOff = this.height / 2.0F;
      pGuiGraphics.pose().pushMatrix();
      pGuiGraphics.pose().translate(xOff, yOff);
      pGuiGraphics.pose().rotate(Mth.DEG_TO_RAD * Mth.sin((float)(Minecraft.getInstance().player.tickCount * 0.015)));
      pGuiGraphics.pose().translate(-xOff, -yOff);
   }

   @Override
   protected void extractLabels(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY) {
      assert Minecraft.getInstance().player != null;
      float motion = Mth.sin((float)(Minecraft.getInstance().player.tickCount * 0.2)) * 1.0F;
      Color color = Color.ofRGBA(0.75F + motion * 0.25F, 0.75F + motion * 0.25F, 1.0F, 1.0F);
      pGuiGraphics.item(new ItemStack(CSBlocks.STARLIT_FACTORY.get()), this.titleLabelX - 5, this.titleLabelY - 22);
      FormattedCharSequence title = this.title.getVisualOrderText();
      int x = this.titleLabelX + 15;
      int y = this.titleLabelY - 15;
      int outline = ARGB.opaque(color.darker(5.0F).getColor());

      // GUI version of Font#drawInBatch8xOutline.
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            if (dx != 0 || dy != 0) {
               pGuiGraphics.text(this.font, title, x + dx, y + dy, outline, false);
            }
         }
      }

      pGuiGraphics.text(this.font, title, x, y, color.argbInt(), false);
   }

   protected void renderBg(GuiGraphicsExtractor pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
      assert Minecraft.getInstance().player != null;
      float motion = Mth.sin((float)(Minecraft.getInstance().player.tickCount * 0.05)) * 1.0F;
      float motion2 = Mth.cos((float)(Minecraft.getInstance().player.tickCount * 0.05)) * 1.0F;

      for (StarlitFactoryScreen.FactoryStar star : this.stars) {
         if (star.tickCount < 1000) {
            star.render(pGuiGraphics);
         }
      }

      // Was RenderSystem.setShaderColor before the blits; the tint is now passed to each blit.
      int tint = ARGB.colorFromFloat(1.0F, 0.95F + motion * 0.05F, 0.95F + motion2 * 0.05F, 1.0F);
      this.blit(pGuiGraphics, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, tint);
      int energyBurnTime = this.menu.data.get(0);
      int energyAmount = this.menu.data.get(1);
      int factoryForgeTime = this.menu.data.get(2);
      int maxFactoryForgeTime = this.menu.data.get(3);
      boolean isHoldingValidRecipe = this.menu.data.get(4) == 1;
      double burnProgress = energyBurnTime / 100.0;
      this.blit(pGuiGraphics, this.leftPos + 135, this.topPos + 30, 193, 16, (int)(burnProgress * 14.0), 2, tint);
      double energyAmountProgress = energyAmount / 1000.0;
      int vOffset = (int)(52.0 - energyAmountProgress * 52.0);
      this.blit(pGuiGraphics, this.leftPos + 152, this.topPos + 17 + vOffset, 176, vOffset, 16, (int)(energyAmountProgress * 52.0), tint);
      double forgeProgress = (double)factoryForgeTime / maxFactoryForgeTime;
      this.blit(pGuiGraphics, this.leftPos + 62, this.topPos + 3, 208, 0, 44, (int)(forgeProgress * 75.0), tint);
      if (isHoldingValidRecipe) {
         this.blit(pGuiGraphics, this.leftPos + 26, this.topPos + 34, 192, 0, 16, 15, tint);
      }
   }

   private void blit(GuiGraphicsExtractor pGuiGraphics, int x, int y, int u, int v, int width, int height, int tint) {
      pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, FACTORY_GUI, x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE, tint);
   }

   public static class FactoryStar {
      private final int centerX;
      private final int centerY;
      private final double speedX;
      private final double speedY;
      public float scale;
      public int tickCount;
      public boolean isReverse;

      public FactoryStar(int centerX, int centerY, double speedX, double speedY) {
         this.centerX = centerX;
         this.centerY = centerY;
         this.speedX = speedX;
         this.speedY = speedY;
         this.scale = 1.0F + Minecraft.getInstance().player.getRandom().nextFloat() * 0.5F;
         this.isReverse = Minecraft.getInstance().player.getRandom().nextBoolean();
      }

      public void render(GuiGraphicsExtractor pGuiGraphics) {
         this.tickCount++;
         assert Minecraft.getInstance().player != null;
         // 1.21.1 set the shader alpha to 1 + sin, which the GPU clamped to [0, 1].
         float alpha = Mth.clamp(0.5F + Mth.sin(this.tickCount * 0.02F) + 0.5F, 0.0F, 1.0F);
         pGuiGraphics.pose().pushMatrix();
         double xOff = this.centerX + this.tickCount * this.speedX;
         double yOff = this.centerY + this.tickCount * this.speedY;
         pGuiGraphics.pose().rotate(Mth.DEG_TO_RAD * this.tickCount * (this.isReverse ? -0.2F : 0.2F));
         pGuiGraphics.pose().scale(this.scale, this.scale);
         pGuiGraphics.blit(
            RenderPipelines.GUI_TEXTURED,
            StarlitFactoryScreen.FACTORY_GUI,
            (int)xOff,
            (int)yOff,
            192,
            32,
            16,
            16,
            TEXTURE_SIZE,
            TEXTURE_SIZE,
            ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F)
         );
         pGuiGraphics.pose().popMatrix();
      }
   }
}
