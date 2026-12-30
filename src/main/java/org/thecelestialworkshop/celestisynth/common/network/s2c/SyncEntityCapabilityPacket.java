package org.thecelestialworkshop.celestisynth.common.network.s2c;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapability;
import org.thecelestialworkshop.celestisynth.common.capabilities.CSEntityCapabilityProvider;

public record SyncEntityCapabilityPacket(int entityId, CompoundTag data) implements CustomPacketPayload {
   public static final Type<SyncEntityCapabilityPacket> TYPE = new Type(Celestisynth.prefix("sync_entity_capability"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncEntityCapabilityPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      SyncEntityCapabilityPacket::entityId,
      ByteBufCodecs.COMPOUND_TAG,
      SyncEntityCapabilityPacket::data,
      SyncEntityCapabilityPacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(SyncEntityCapabilityPacket packet, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Minecraft instance = Minecraft.getInstance();
         if (instance.level != null) {
            if (instance.level.getEntity(packet.entityId) instanceof LivingEntity living) {
               ((CSEntityCapability)living.getData(CSEntityCapabilityProvider.CAPABILITY)).deserializeNBT(living.registryAccess(), packet.data);
            }
         }
      });
   }
}
