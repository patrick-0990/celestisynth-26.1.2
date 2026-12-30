package org.thecelestialworkshop.celestisynth.client.renderers.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Matrix4f;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;
import org.thecelestialworkshop.celestisynth.manager.CSConfigManager;
import software.bernie.geckolib.util.Color;

public class CSGuiRenderer {
   public RenderGuiEvent event;
   public GuiGraphics gui;
   public PoseStack pose;
   public Matrix4f poseMatrix;
   public BufferSource buffer;
   public Font font;

   public CSGuiRenderer(RenderGuiEvent event) {
      this.event = event;
      this.gui = event.getGuiGraphics();
      this.pose = this.gui.pose();
      this.poseMatrix = this.pose.last().pose();
      this.buffer = this.gui.bufferSource();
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
            this.font
               .drawInBatch8xOutline(
                  text.getVisualOrderText(),
                  pointerX + xOffset - txt,
                  pointerY + yOffset,
                  pulse.argbInt(),
                  modifiedPulse.argbInt(),
                  this.poseMatrix.scale(1.5F),
                  this.buffer,
                  15728880
               );
            this.poseMatrix.normal().scale(1.5F);
         }
      }
   }
}
