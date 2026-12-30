package org.thecelestialworkshop.celestisynth.common.network.c2s;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.network.s2c.ShakeScreenToAllPacket;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;

public record ShakeScreenForAllPacket(UUID playerId, int duration, int fadeOutStart, float intensity) implements CustomPacketPayload {
   public static final Type<ShakeScreenForAllPacket> TYPE = new Type(Celestisynth.prefix("shake_screen_for_all"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ShakeScreenForAllPacket> STREAM_CODEC = StreamCodec.composite(
      UUIDUtil.STREAM_CODEC,
      ShakeScreenForAllPacket::playerId,
      ByteBufCodecs.VAR_INT,
      ShakeScreenForAllPacket::duration,
      ByteBufCodecs.VAR_INT,
      ShakeScreenForAllPacket::fadeOutStart,
      ByteBufCodecs.FLOAT,
      ShakeScreenForAllPacket::intensity,
      ShakeScreenForAllPacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ShakeScreenForAllPacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(() -> CSNetworkManager.sendToAll(new ShakeScreenToAllPacket(packet.playerId, packet.duration, packet.fadeOutStart, packet.intensity)));
   }
}
