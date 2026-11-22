package com.inolia_zaicek.more_mod_tetra.Network.Packet;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Client.MMTFlightHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MMTPlayerFlyPacketS2C(int maxFlyTicks, double flySpeed) implements CustomPacketPayload {
   public static final Type<MMTPlayerFlyPacketS2C> TYPE = new Type<>(
      ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "mmt_fly")
   );
   public static final StreamCodec<FriendlyByteBuf, MMTPlayerFlyPacketS2C> STREAM_CODEC = StreamCodec.of(
      (friendlyByteBuf, packet) -> {
         friendlyByteBuf.writeInt(packet.maxFlyTicks);
         friendlyByteBuf.writeDouble(packet.flySpeed);
      },
      friendlyByteBuf -> new MMTPlayerFlyPacketS2C(friendlyByteBuf.readInt(), friendlyByteBuf.readDouble())
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(MMTPlayerFlyPacketS2C packet, IPayloadContext context) {
      context.enqueueWork(() -> MMTFlightHandler.handleFlyPacket(packet));
   }
}
