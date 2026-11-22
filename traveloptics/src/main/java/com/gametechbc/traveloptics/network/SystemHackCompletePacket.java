package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack.SystemHackLevels;
import com.gametechbc.traveloptics.api.system_hack.ISystemHackProgressEntity;
import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.gametechbc.traveloptics.network.compat.Context;

public class SystemHackCompletePacket {
   private static final double MAX_INTERACT_DISTANCE_SQR = 144.0;
   private final int entityId;
   private final int levelIndex;

   public SystemHackCompletePacket(int entityId, int levelIndex) {
      this.entityId = entityId;
      this.levelIndex = levelIndex;
   }

   public SystemHackCompletePacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
      this.levelIndex = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
      buf.writeInt(this.levelIndex);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(
         () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
               Entity entity = player.level().getEntity(this.entityId);
               if (entity instanceof ISystemHackProgressEntity terminal) {
                  if (!(player.distanceToSqr(entity) > 144.0)) {
                     SystemHackLevel level = SystemHackLevels.byIndex(this.levelIndex);
                     if (level != null) {
                        UUID playerId = player.getUUID();
                        int completed = terminal.getCompletedHackLevels(playerId);
                        if (this.levelIndex <= completed + 1) {
                           if (this.levelIndex == completed + 1) {
                              terminal.setCompletedHackLevels(playerId, this.levelIndex);
                              TOGeneralUtils.grantLootInPouch(
                                 player,
                                 terminal.getHackRewardTable(level),
                                 Component.translatable("item.traveloptics.treasure_pouch.system_hack", new Object[]{this.levelIndex})
                              );
                           }

                           TravelopticsMessages.sendToPlayer(new SyncSystemHackProgressPacket(this.entityId, terminal.getCompletedHackLevels(playerId)), player);
                        }
                     }
                  }
               }
            }
         }
      );
      context.setPacketHandled(true);
      return true;
   }
}
