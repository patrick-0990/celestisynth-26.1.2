package org.thecelestialworkshop.celestisynth.common.network.c2s;

import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.animation.layered.ModifierLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.animation.player.AnimationManager;
import org.thecelestialworkshop.celestisynth.api.animation.player.CSAnimator;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;

public record UpdateAnimationToAllPacket(int layerIndex, int playerId, Identifier animId) implements CustomPacketPayload {
   public static final Type<UpdateAnimationToAllPacket> TYPE = new Type(Celestisynth.prefix("update_animation_to_all"));
   public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAnimationToAllPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      UpdateAnimationToAllPacket::layerIndex,
      ByteBufCodecs.VAR_INT,
      UpdateAnimationToAllPacket::playerId,
      Identifier.STREAM_CODEC,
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
         if (player instanceof Avatar avatar) {
            animatePlayer(packet.layerIndex, packet.animId, avatar);
         }
      });
   }

   public static void animatePlayer(int layerIndex, Identifier animId, Avatar player) {
      ModifierLayer<IAnimation> layer = switch (layerIndex) {
         case 0 -> CSAnimator.animationData.get(player);
         case 1 -> CSAnimator.otherAnimationData.get(player);
         case 2 -> CSAnimator.mirroredAnimationData.get(player);
         default -> throw new IllegalStateException("Invalid layer index!");
      };
      if (layer != null) {
         PlayerAnimationContainer animation = CSPlayerAnimations.REGISTRY.getValue(animId);
         if (animation == null) {
            Celestisynth.LOGGER.warn("Failed to capture animation for server sync: " + animId);
         }

         if (layerIndex == 0) {
            AnimationManager.playAnimation(null, player, CSAnimator.mirroredAnimationData.get(player));
         }

         if (layerIndex == 2) {
            AnimationManager.playAnimation(null, player, CSAnimator.animationData.get(player));
         }

         AnimationManager.playAnimation(animation != null && animation != CSPlayerAnimations.CLEAR.get() ? animation.asAnimation() : null, player, layer);
      }
   }
}
