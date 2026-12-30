package org.thecelestialworkshop.celestisynth.common.network.c2s;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.CSAnimator;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;

public record UpdateAnimationToAllPacket(int layerIndex, int playerId, ResourceLocation animId) implements CustomPacketPayload {
   public static final Type<UpdateAnimationToAllPacket> TYPE = new Type(Celestisynth.prefix("update_animation_to_all"));
   public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAnimationToAllPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      UpdateAnimationToAllPacket::layerIndex,
      ByteBufCodecs.VAR_INT,
      UpdateAnimationToAllPacket::playerId,
      ResourceLocation.STREAM_CODEC,
      UpdateAnimationToAllPacket::animId,
      UpdateAnimationToAllPacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(UpdateAnimationToAllPacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Minecraft instance = Minecraft.getInstance();
         Entity player = instance.level.getEntity(packet.playerId);
         animatePlayer(packet.layerIndex, packet.animId, (AbstractClientPlayer)player);
      });
   }

   public static void animatePlayer(int layerIndex, ResourceLocation animId, AbstractClientPlayer player) {
      ModifierLayer<IAnimation> layer = switch (layerIndex) {
         case 0 -> (ModifierLayer)CSAnimator.animationData.get(player);
         case 1 -> (ModifierLayer)CSAnimator.otherAnimationData.get(player);
         case 2 -> (ModifierLayer)CSAnimator.mirroredAnimationData.get(player);
         default -> throw new IllegalStateException("Invalid layer index!");
      };
      if (layer != null) {
         PlayerAnimationContainer animation = (PlayerAnimationContainer)CSPlayerAnimations.REGISTRY.get(animId);
         if (animation == null) {
            Celestisynth.LOGGER.warn("Failed to capture animation for server sync: " + animId);
         }

         if (layerIndex == 0) {
            AnimationManager.playAnimation(null, (ModifierLayer<IAnimation>)CSAnimator.mirroredAnimationData.get(player));
         }

         if (layerIndex == 2) {
            AnimationManager.playAnimation(null, (ModifierLayer<IAnimation>)CSAnimator.animationData.get(player));
         }

         AnimationManager.playAnimation(animation != null && animation != CSPlayerAnimations.CLEAR.get() ? animation.asAnimation() : null, layer);
      }
   }
}
