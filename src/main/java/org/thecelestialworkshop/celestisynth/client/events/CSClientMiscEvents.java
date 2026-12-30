package org.thecelestialworkshop.celestisynth.client.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Post;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Pre;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Texture;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.state.CSRenderData;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;
import org.thecelestialworkshop.celestisynth.api.item.CSWeapon;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.FrostboundGeoLayer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.CSGuiRenderer;
import org.thecelestialworkshop.celestisynth.client.renderers.misc.tooltips.CSTooltipRenderer;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;
import org.thecelestialworkshop.celestisynth.common.item.weapons.AquafloraItem;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.entity.CompileEntityRenderLayersEvent;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

public class CSClientMiscEvents {
   @SubscribeEvent
   public static void onGeoEntityRender(CompileEntityRenderLayersEvent<?, ?> event) {
      addFrostboundLayer(event);
   }

   private static <T extends Entity & GeoAnimatable, R extends EntityRenderState & GeoRenderState> void addFrostboundLayer(
      CompileEntityRenderLayersEvent<T, R> event
   ) {
      event.addLayer(new FrostboundGeoLayer<>(event.getRenderer()));
   }

   @SubscribeEvent
   public static void onScreenRender(Opening event) {
      Player player = Minecraft.getInstance().player;
      if (player != null && !player.isDeadOrDying()) {
         if (event.getNewScreen() instanceof AbstractContainerScreen) {
            if (isMidSkill(player.getMainHandItem()) || isMidSkill(player.getOffhandItem())) {
               event.setCanceled(true);
            }
         }
      }
   }

   public static boolean isMidSkill(ItemStack stack) {
      if (!(stack.getItem() instanceof CSWeapon)) {
         return false;
      }

      CompoundTag data = StackTagUtil.elementOrNull(stack, "csController");
      return data != null && data.getBooleanOr("cs.hasAnimationBegun", false);
   }

   @SubscribeEvent
   public static void onLivingRender(Pre<?, ?, ?> event) {
      if (CSRenderData.has(event.getRenderState(), CSRenderData.TRUE_INVISIBLE)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onTooltipTexture(Texture event) {
      CSTooltipRenderer.manageTooltipStyle(event);
   }

   @SubscribeEvent
   public static void onRenderGuiPre(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) {
      new CSGuiRenderer(event).renderGuiAdditionsPre();
   }

   @SubscribeEvent
   public static void onRenderGuiPost(Post event) {
      new CSGuiRenderer(event).renderGuiAdditionsPost();
   }

   @SubscribeEvent
   public static void onCameraSetup(ComputeCameraAngles event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         PlayerMixinSupport supportedPlayer = (PlayerMixinSupport)player;
         if (!mc.options.getCameraType().isFirstPerson()) {
            checkAndSetAngle(event, player.getOffhandItem());
            checkAndSetAngle(event, player.getMainHandItem());
         }

         float delta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
         float ticksExistedDelta = player.tickCount + delta;
         float intensity = supportedPlayer.getScreenShakeIntensity();
         float duration = supportedPlayer.getScreenShakeDuration();
         if (duration > 0.0F && !Minecraft.getInstance().isPaused() && mc.level.isClientSide()) {
            event.setPitch((float)(event.getPitch() + intensity * Math.cos(ticksExistedDelta * 3.0F + 2.0F) * 25.0));
            event.setYaw((float)(event.getYaw() + intensity * Math.cos(ticksExistedDelta * 5.0F + 1.0F) * 25.0));
            event.setRoll((float)(event.getRoll() + intensity * Math.cos(ticksExistedDelta * 4.0F) * 25.0));
         }
      }
   }

   @SubscribeEvent
   public static void onCameraZoom(ComputeFov event) {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.options.getCameraType().isFirstPerson()) {
         checkAndSetFOV(event, mc.player.getOffhandItem());
         checkAndSetFOV(event, mc.player.getMainHandItem());
      }
   }

   @SubscribeEvent
   public static void onToolTipComponent(GatherComponents event) {
      CSTooltipRenderer.manageCelestialTooltips(event);
   }

   /** Scrolling a celestial weapon tooltip, formerly mixins overriding mouseScrolled in both inventory screens. */
   @SubscribeEvent
   public static void onScreenScroll(ScreenEvent.MouseScrolled.Pre event) {
      if (showsCelestialTooltips(event.getScreen()) && Minecraft.getInstance().player != null) {
         CSTooltipRenderer.manageTooltipScrolling(event.getScrollDeltaY());
      }
   }

   /** Shift or Ctrl switches the tooltip between passives and skills, formerly keyPressed mixins. */
   @SubscribeEvent
   public static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
      if (showsCelestialTooltips(event.getScreen()) && Minecraft.getInstance().player != null) {
         CSTooltipRenderer.manageKeyPress(event.getKeyCode());
      }
   }

   private static boolean showsCelestialTooltips(Screen screen) {
      return screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen;
   }

   private static void checkAndSetAngle(ComputeCameraAngles event, ItemStack itemStack) {
      if (itemStack.getItem() instanceof AquafloraItem) {
         CompoundTag tagElement = StackTagUtil.elementOrNull(itemStack, "csController");
         if (tagElement != null && tagElement.getBooleanOr("cs.hasAnimationBegun", false) && tagElement.getBooleanOr("cs.atkOngoing", false)) {
            event.setPitch(90.0F);
         }
      }
   }

   private static void checkAndSetFOV(ComputeFov event, ItemStack itemStack) {
      CompoundTag tagElement = StackTagUtil.elementOrNull(itemStack, "csController");
      if (tagElement != null && itemStack.getItem() instanceof AquafloraItem var3) {
         ;
      }
   }
}
