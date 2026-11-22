package com.inolia_zaicek.more_mod_tetra.Network;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Network.Packet.GhostSwordPacket;
import com.inolia_zaicek.more_mod_tetra.Network.Packet.MMTPlayerFlyPacketS2C;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(
   modid = "more_mod_tetra",
   bus = Bus.MOD
)
public class MMTNetworkHandler {
   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(MMTPlayerFlyPacketS2C.TYPE, MMTPlayerFlyPacketS2C.STREAM_CODEC, MMTPlayerFlyPacketS2C::handle);
      registrar.playToServer(GhostSwordPacket.TYPE, GhostSwordPacket.STREAM_CODEC, GhostSwordPacket::handle);
   }
}
