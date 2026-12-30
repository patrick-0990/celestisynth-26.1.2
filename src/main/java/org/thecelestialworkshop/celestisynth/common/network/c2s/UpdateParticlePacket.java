package org.thecelestialworkshop.celestisynth.common.network.c2s;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.network.s2c.UpdateGroupedParticlePacket;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;

public record UpdateParticlePacket(ParticleType<?> particle, double x, double y, double z, float xSpeed, float ySpeed, float zSpeed)
   implements CustomPacketPayload {
   public static final Type<UpdateParticlePacket> TYPE = new Type(Celestisynth.prefix("update_particle"));
   public static final StreamCodec<RegistryFriendlyByteBuf, UpdateParticlePacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      buf.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(packet.particle));
      buf.writeDouble(packet.x);
      buf.writeDouble(packet.y);
      buf.writeDouble(packet.z);
      buf.writeFloat(packet.xSpeed);
      buf.writeFloat(packet.ySpeed);
      buf.writeFloat(packet.zSpeed);
   }, buf -> {
      ParticleType<?> type = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(buf.readResourceLocation());
      return new UpdateParticlePacket(type, buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat());
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(UpdateParticlePacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(
         () -> CSNetworkManager.sendToAll(
            new UpdateGroupedParticlePacket(
               packet.particle,
               packet.particle.getOverrideLimiter(),
               packet.x,
               packet.y,
               packet.z,
               0.0F,
               0.0F,
               0.0F,
               packet.xSpeed,
               packet.ySpeed,
               packet.zSpeed,
               1
            )
         )
      );
   }
}
