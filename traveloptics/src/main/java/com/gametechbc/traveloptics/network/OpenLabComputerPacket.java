package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import com.gametechbc.traveloptics.util.TravelopticsClientHelper;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class OpenLabComputerPacket {
   private final int entityId;
   private final int completedHackLevels;
   private final boolean verified;

   public OpenLabComputerPacket(int entityId, int completedHackLevels, boolean verified) {
      this.entityId = entityId;
      this.completedHackLevels = completedHackLevels;
      this.verified = verified;
   }

   public OpenLabComputerPacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
      this.completedHackLevels = buf.readInt();
      this.verified = buf.readBoolean();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
      buf.writeInt(this.completedHackLevels);
      buf.writeBoolean(this.verified);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> {
         SystemHackClientData.link(this.entityId, this.completedHackLevels);
         TravelopticsClientHelper.openLabComputerScreen(this.verified);
      });
      context.setPacketHandled(true);
      return true;
   }
}
