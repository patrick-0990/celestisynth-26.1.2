package org.thecelestialworkshop.celestisynth.common.network.s2c;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;

public record UpdateGroupedParticlePacket(
   ParticleType<?> particle,
   boolean overrideLimiter,
   double x,
   double y,
   double z,
   float xDist,
   float yDist,
   float zDist,
   float xSpeed,
   float ySpeed,
   float zSpeed,
   int count
) implements CustomPacketPayload {
   public static final Type<UpdateGroupedParticlePacket> TYPE = new Type(Celestisynth.prefix("update_grouped_particle"));
   public static final StreamCodec<RegistryFriendlyByteBuf, UpdateGroupedParticlePacket> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> {
         buf.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(packet.particle));
         buf.writeBoolean(packet.overrideLimiter);
         buf.writeDouble(packet.x);
         buf.writeDouble(packet.y);
         buf.writeDouble(packet.z);
         buf.writeFloat(packet.xDist);
         buf.writeFloat(packet.yDist);
         buf.writeFloat(packet.zDist);
         buf.writeFloat(packet.xSpeed);
         buf.writeFloat(packet.ySpeed);
         buf.writeFloat(packet.zSpeed);
         buf.writeInt(packet.count);
      },
      buf -> {
         ParticleType<?> type = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(buf.readResourceLocation());
         return new UpdateGroupedParticlePacket(
            type,
            buf.readBoolean(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readInt()
         );
      }
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(UpdateGroupedParticlePacket packet, IPayloadContext ctx) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         if (packet.count == 0) {
            try {
               minecraft.level
                  .addAlwaysVisibleParticle((ParticleOptions)packet.particle, true, packet.x, packet.y, packet.z, packet.xSpeed, packet.ySpeed, packet.zSpeed);
            } catch (Throwable throwable1) {
               Celestisynth.LOGGER.warn("Could not spawn particle effect {}", packet.particle);
            }
         } else {
            for (int i = 0; i < packet.count; i++) {
               double xOffset = minecraft.level.getRandom().nextGaussian() * packet.xDist;
               double yOffset = minecraft.level.getRandom().nextGaussian() * packet.yDist;
               double zOffset = minecraft.level.getRandom().nextGaussian() * packet.zDist;

               try {
                  minecraft.level
                     .addAlwaysVisibleParticle(
                        (ParticleOptions)packet.particle,
                        true,
                        packet.x + xOffset,
                        packet.y + yOffset,
                        packet.z + zOffset,
                        packet.xSpeed,
                        packet.ySpeed,
                        packet.zSpeed
                     );
               } catch (Throwable throwable) {
                  Celestisynth.LOGGER.warn("Could not spawn particle effect {}", packet.particle);
               }
            }
         }
      }
   }
}
