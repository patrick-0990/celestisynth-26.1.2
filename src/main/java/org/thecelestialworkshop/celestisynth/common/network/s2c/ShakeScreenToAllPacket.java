package org.thecelestialworkshop.celestisynth.common.network.s2c;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.api.mixin.PlayerMixinSupport;

public record ShakeScreenToAllPacket(UUID playerId, int duration, int fadeOutStart, float intensity) implements CustomPacketPayload {
   public static final Type<ShakeScreenToAllPacket> TYPE = new Type(Celestisynth.prefix("shake_screen_to_all"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ShakeScreenToAllPacket> STREAM_CODEC = StreamCodec.composite(
      UUIDUtil.STREAM_CODEC,
      ShakeScreenToAllPacket::playerId,
      ByteBufCodecs.VAR_INT,
      ShakeScreenToAllPacket::duration,
      ByteBufCodecs.VAR_INT,
      ShakeScreenToAllPacket::fadeOutStart,
      ByteBufCodecs.FLOAT,
      ShakeScreenToAllPacket::intensity,
      ShakeScreenToAllPacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ShakeScreenToAllPacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Minecraft instance = Minecraft.getInstance();
         if (instance.level.getPlayerByUUID(packet.playerId) instanceof PlayerMixinSupport pms) {
            pms.setScreenShakeDuration(packet.duration);
            pms.setScreenShakeFadeoutBegin(packet.fadeOutStart);
            pms.setScreenShakeIntensity(packet.intensity);
         }
      });
   }
}
