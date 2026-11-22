package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class SyncSystemHackProgressPacket {
   private final int entityId;
   private final int completedLevels;

   public SyncSystemHackProgressPacket(int entityId, int completedLevels) {
      this.entityId = entityId;
      this.completedLevels = completedLevels;
   }

   public SyncSystemHackProgressPacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
      this.completedLevels = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
      buf.writeInt(this.completedLevels);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> SystemHackClientData.updateProgress(this.entityId, this.completedLevels));
      context.setPacketHandled(true);
      return true;
   }
}
