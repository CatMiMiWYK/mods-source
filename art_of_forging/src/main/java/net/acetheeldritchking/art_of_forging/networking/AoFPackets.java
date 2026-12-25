package net.acetheeldritchking.art_of_forging.networking;

import net.acetheeldritchking.art_of_forging.networking.packet.LifeStealParticlesS2CPacket;
import net.acetheeldritchking.art_of_forging.networking.packet.SoulChargedParticlesS2CPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class AoFPackets {
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(
                LifeStealParticlesS2CPacket.TYPE,
                LifeStealParticlesS2CPacket.STREAM_CODEC,
                (payload, context) -> payload.handle(context)
        );
        registrar.playToClient(
                SoulChargedParticlesS2CPacket.TYPE,
                SoulChargedParticlesS2CPacket.STREAM_CODEC,
                (payload, context) -> payload.handle(context)
        );
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToEntity(CustomPacketPayload message, Entity entity) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, message);
    }
}
