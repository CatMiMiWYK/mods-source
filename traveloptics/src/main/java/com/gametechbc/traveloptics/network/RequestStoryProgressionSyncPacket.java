package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionProvider;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import com.gametechbc.traveloptics.network.compat.Context;

public class RequestStoryProgressionSyncPacket {
   public RequestStoryProgressionSyncPacket() {
   }

   public RequestStoryProgressionSyncPacket(FriendlyByteBuf buf) {
   }

   public void toBytes(FriendlyByteBuf buf) {
   }

   public boolean handle(Supplier<Context> supplier) {
      Context ctx = supplier.get();
      ctx.enqueueWork(() -> {
         ServerPlayer player = ctx.getSender();
         if (player != null) {
            PlayerStoryProgressionProvider.of(player).ifPresent(data -> data.syncToPlayer(player));
         }
      });
      ctx.setPacketHandled(true);
      return true;
   }
}
