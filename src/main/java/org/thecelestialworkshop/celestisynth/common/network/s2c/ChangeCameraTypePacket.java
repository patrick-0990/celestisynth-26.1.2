package org.thecelestialworkshop.celestisynth.common.network.s2c;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public record ChangeCameraTypePacket(int playerTarget, int enumID) implements CustomPacketPayload {
   public static final Type<ChangeCameraTypePacket> TYPE = new Type(Celestisynth.prefix("change_camera_type"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ChangeCameraTypePacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, ChangeCameraTypePacket::playerTarget, ByteBufCodecs.VAR_INT, ChangeCameraTypePacket::enumID, ChangeCameraTypePacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ChangeCameraTypePacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Minecraft instance = Minecraft.getInstance();
         if (instance.player.getId() == packet.playerTarget) {
            instance.options.setCameraType(CameraType.values()[packet.enumID]);
         }
      });
   }
}
