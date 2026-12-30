package org.thecelestialworkshop.celestisynth.manager;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.thecelestialworkshop.celestisynth.common.network.c2s.ShakeScreenForAllPacket;
import org.thecelestialworkshop.celestisynth.common.network.c2s.UpdateAnimationToAllPacket;
import org.thecelestialworkshop.celestisynth.common.network.c2s.UpdateParticlePacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.BlockEntitySetSlotPacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.ChangeCameraTypePacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.SetAnimationPacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.ShakeScreenToAllPacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.SyncEntityCapabilityPacket;
import org.thecelestialworkshop.celestisynth.common.network.s2c.UpdateGroupedParticlePacket;

public class CSNetworkManager {
   @SubscribeEvent
   public static void registerPackets(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("celestisynth").versioned("1.0");
      registrar.playToServer(SetAnimationPacket.TYPE, SetAnimationPacket.STREAM_CODEC, SetAnimationPacket::handle);
      registrar.playToServer(ShakeScreenForAllPacket.TYPE, ShakeScreenForAllPacket.STREAM_CODEC, ShakeScreenForAllPacket::handle);
      registrar.playToServer(UpdateParticlePacket.TYPE, UpdateParticlePacket.STREAM_CODEC, UpdateParticlePacket::handle);
      registrar.playToClient(ChangeCameraTypePacket.TYPE, ChangeCameraTypePacket.STREAM_CODEC, ChangeCameraTypePacket::handle);
      registrar.playToClient(ShakeScreenToAllPacket.TYPE, ShakeScreenToAllPacket.STREAM_CODEC, ShakeScreenToAllPacket::handle);
      registrar.playToClient(UpdateGroupedParticlePacket.TYPE, UpdateGroupedParticlePacket.STREAM_CODEC, UpdateGroupedParticlePacket::handle);
      registrar.playToClient(UpdateAnimationToAllPacket.TYPE, UpdateAnimationToAllPacket.STREAM_CODEC, UpdateAnimationToAllPacket::handle);
      registrar.playToClient(BlockEntitySetSlotPacket.TYPE, BlockEntitySetSlotPacket.STREAM_CODEC, BlockEntitySetSlotPacket::handle);
      registrar.playToClient(SyncEntityCapabilityPacket.TYPE, SyncEntityCapabilityPacket.STREAM_CODEC, SyncEntityCapabilityPacket::handle);
   }

   public static void sendToServer(CustomPacketPayload message) {
      ClientPacketDistributor.sendToServer(message);
   }

   public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, message, new CustomPacketPayload[0]);
   }

   public static void sendToPlayersNearby(CustomPacketPayload message, Entity entity) {
      PacketDistributor.sendToPlayersTrackingEntity(entity, message, new CustomPacketPayload[0]);
   }

   public static void sendToPlayersNearbyAndSelf(CustomPacketPayload message, ServerPlayer player) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, message, new CustomPacketPayload[0]);
   }

   public static void sendToAll(CustomPacketPayload message) {
      PacketDistributor.sendToAllPlayers(message, new CustomPacketPayload[0]);
   }
}
