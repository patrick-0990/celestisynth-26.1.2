package org.thecelestialworkshop.celestisynth.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.bettercombat.api.MinecraftClient_BetterCombat;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.thecelestialworkshop.celestisynth.api.item.CSGeoItem;
import org.thecelestialworkshop.celestisynth.client.models.item.CSGeoWeaponModel;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.layer.CSGeoWeaponLayer;
import org.thecelestialworkshop.celestisynth.common.compat.bettercombat.SwingParticleContainer;
import org.thecelestialworkshop.celestisynth.common.item.weapons.FrostboundItem;
import org.thecelestialworkshop.celestisynth.common.network.c2s.UpdateParticlePacket;
import org.thecelestialworkshop.celestisynth.manager.CSIntegrationManager;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;
import org.thecelestialworkshop.celestisynth.util.StackTagUtil;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class CSGeoWeaponRenderer<T extends Item & CSGeoItem> extends GeoItemRenderer<T> {
   public CSGeoWeaponRenderer() {
      super(new CSGeoWeaponModel());
      ((CSGeoWeaponModel)this.getGeoModel()).renderer = this;
      this.addRenderLayer(new CSGeoWeaponLayer(this));
   }

   public RenderType getRenderType(T animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityCutout(texture);
   }

   public void renderRecursively(
      PoseStack poseStack,
      T animatable,
      GeoBone bone,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      CompoundTag data = StackTagUtil.rootOrNull(this.getCurrentItemStack());
      if (data != null && data.getBoolean("shadow")) {
         colour &= -16777216;
      }

      super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
   }

   public static void particleHandler(@NotNull LivingEntity pLivingEntity, ItemStack pItemStack, @NotNull PoseStack pPoseStack) {
      if (CSIntegrationManager.checkBetterCombat()
         && !Minecraft.getInstance().isPaused()
         && pLivingEntity instanceof Player player
         && player.getUUID() == Minecraft.getInstance().player.getUUID()
         && pItemStack.getItem() instanceof CSGeoItem item
         && item.getSwingContainer(pLivingEntity, pItemStack) != null
         && Minecraft.getInstance() instanceof MinecraftClient_BetterCombat bcPlayer
         && bcPlayer.isWeaponSwingInProgress()) {
         SwingParticleContainer swingContainer = item.getSwingContainer(pLivingEntity, pItemStack);
         CameraType cameraType = Minecraft.getInstance().options.getCameraType();
         Matrix4f localMatrix = new Matrix4f(pPoseStack.last().pose());
         double xR = cameraType == CameraType.THIRD_PERSON_FRONT ? Math.toRadians(pLivingEntity.getXRot()) : -Math.toRadians(pLivingEntity.getXRot());
         double yR = cameraType == CameraType.THIRD_PERSON_FRONT ? -Math.toRadians(pLivingEntity.getYRot()) : -Math.toRadians(pLivingEntity.getYRot() - 180.0F);
         Vector4f relativePosition = new Vector4f().mulProject(localMatrix).rotateX((float)xR).rotateY((float)yR).mul(swingContainer.sizeMult());
         double x = pLivingEntity.getX() + relativePosition.x();
         double y = pLivingEntity.getY() + relativePosition.y() + 2.0 + (swingContainer.sizeMult() - 1.5) * 0.3333;
         double z = pLivingEntity.getZ() + relativePosition.z();
         if (cameraType == CameraType.THIRD_PERSON_BACK) {
            Vec3 lookAngle = pLivingEntity.getLookAngle().scale(swingContainer.sizeMult() * 4.0F);
            x -= lookAngle.x();
            y -= lookAngle.y();
            z -= lookAngle.z();
         } else if (cameraType == CameraType.THIRD_PERSON_FRONT) {
            Vec3 lookAngle = pLivingEntity.getLookAngle().scale(swingContainer.sizeMult() * 4.3333 - (swingContainer.sizeMult() - 3.0F));
            x += lookAngle.x();
            y += lookAngle.y();
            z += lookAngle.z();
         }

         Vector3d positions = new Vector3d(x, y, z);
         CSNetworkManager.sendToServer(new UpdateParticlePacket(swingContainer.particleType(), positions.x(), positions.y(), positions.z(), 0.0F, 0.0F, 0.0F));
      }
   }

   public void particleHandler(T animatable) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (!mc.isPaused() && animatable instanceof FrostboundItem) {
         this.model.getBone("particle_em1").ifPresent(emitter -> {
            Vector3d emitterPos = emitter.getWorldPosition();
            player.level().addParticle(ParticleTypes.SNOWFLAKE, emitterPos.x(), emitterPos.y(), emitterPos.z(), 0.0, 0.0, 0.0);
         });
      }
   }
}
