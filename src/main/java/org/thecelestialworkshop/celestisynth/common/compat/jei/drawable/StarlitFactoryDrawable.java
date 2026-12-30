package org.thecelestialworkshop.celestisynth.common.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryScreen;

public class StarlitFactoryDrawable implements IDrawable {
   public int getWidth() {
      return 176;
   }

   public int getHeight() {
      return 79;
   }

   public void draw(GuiGraphicsExtractor guiGraphics, int i, int i1) {
      guiGraphics.blit(StarlitFactoryScreen.FACTORY_GUI, i, i1, 0, 0, this.getWidth(), this.getHeight());
      guiGraphics.blit(StarlitFactoryScreen.FACTORY_GUI, i + 135, i1 + 30, 193, 16, 14, 2);
      guiGraphics.blit(StarlitFactoryScreen.FACTORY_GUI, i + 152, i1 + 17, 176, 0, 16, 52);
      guiGraphics.blit(StarlitFactoryScreen.FACTORY_GUI, i + 26, i1 + 34, 192, 0, 16, 15);
   }
}
