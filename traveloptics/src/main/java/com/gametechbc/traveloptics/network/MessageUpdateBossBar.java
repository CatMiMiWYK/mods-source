package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.TravelopticsMod;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.LogicalSide;
import com.gametechbc.traveloptics.network.compat.Context;

public class MessageUpdateBossBar {
   private UUID bossBar;
   private int renderType;

   public MessageUpdateBossBar(UUID bossBar, int renderType) {
      this.bossBar = bossBar;
      this.renderType = renderType;
   }

   public MessageUpdateBossBar(FriendlyByteBuf buf) {
      this.bossBar = buf.readUUID();
      this.renderType = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeUUID(this.bossBar);
      buf.writeInt(this.renderType);
   }

   public static MessageUpdateBossBar read(FriendlyByteBuf buf) {
      return new MessageUpdateBossBar(buf);
   }

   public static void write(MessageUpdateBossBar message, FriendlyByteBuf buf) {
      message.toBytes(buf);
   }

   public static void handle(MessageUpdateBossBar message, Supplier<Context> context) {
      context.get().setPacketHandled(true);
      context.get().enqueueWork(() -> {
         Player playerSided = context.get().getSender();
         if (net.neoforged.fml.loading.FMLLoader.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            playerSided = TravelopticsMod.PROXY.getClientSidePlayer();
         }

         if (message.renderType == -1) {
            TravelopticsMod.PROXY.removeBossBarRender(message.bossBar);
         } else {
            TravelopticsMod.PROXY.setBossBarRender(message.bossBar, message.renderType);
         }
      });
   }
}
