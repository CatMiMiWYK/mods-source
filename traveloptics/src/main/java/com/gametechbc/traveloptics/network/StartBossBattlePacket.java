package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.boss_screen.IBossTriggerFromScreenEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import com.gametechbc.traveloptics.network.compat.Context;

public class StartBossBattlePacket {
   private final int entityId;
   private final int difficulty;

   public StartBossBattlePacket(int entityId, int difficulty) {
      this.entityId = entityId;
      this.difficulty = difficulty;
   }

   public StartBossBattlePacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
      this.difficulty = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
      buf.writeInt(this.difficulty);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null && player.level() != null && player.level().getEntity(this.entityId) instanceof IBossTriggerFromScreenEntity bossTrigger) {
            bossTrigger.onBattleTrigger(player, this.difficulty);
         }
      });
      context.setPacketHandled(true);
      return true;
   }
}
