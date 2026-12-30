package org.thecelestialworkshop.celestisynth.client.renderers.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.client.models.item.CSGeoWeaponModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.CSGeoWeaponLayer;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;

public class CSGeoWeaponRenderer<T extends Item & CSGeoItem> extends GeoItemRenderer<T> {
   public static final DataTicket<String> MODEL_NAME = DataTicket.create("celestisynth_weapon_model", String.class);
   public static final DataTicket<String> TEXTURE_NAME = DataTicket.create("celestisynth_weapon_texture", String.class);

   public CSGeoWeaponRenderer() {
      super(new CSGeoWeaponModel<>());
      this.withRenderLayer(CSGeoWeaponLayer::new);
   }

   @Override
   public void addRenderData(T animatable, @Nullable RenderData renderData, GeoRenderState renderState, float partialTick) {
      ItemStack stack = renderData != null ? renderData.itemStack() : ItemStack.EMPTY;
      renderState.addGeckolibData(MODEL_NAME, animatable.model(stack));
      renderState.addGeckolibData(TEXTURE_NAME, animatable.texture(stack));
   }

   @Override
   public @Nullable RenderType getRenderType(GeoRenderState renderState, Identifier texture) {
      return RenderTypes.entityCutout(texture);
   }

   /**
    * Weapons marked as "shadow" (Keres shadows) render black while keeping their alpha.
    */
   @Override
   public int getRenderColor(T animatable, @Nullable RenderData renderData, float partialTick) {
      int colour = super.getRenderColor(animatable, renderData, partialTick);
      CompoundTag data = renderData != null ? StackTagUtil.rootOrNull(renderData.itemStack()) : null;
      if (data != null && data.getBooleanOr("shadow", false)) {
         colour &= 0xFF000000;
      }

      return colour;
   }

   public static void particleHandler(@NotNull LivingEntity pLivingEntity, ItemStack pItemStack, @NotNull PoseStack pPoseStack) {
      // TODO(integration): Better Combat swing particles (needs MinecraftClient_BetterCombat on 26.1).
   }
}
