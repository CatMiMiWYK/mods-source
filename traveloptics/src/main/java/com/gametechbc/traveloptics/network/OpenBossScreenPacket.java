package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.util.TravelopticsClientHelper;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class OpenBossScreenPacket {
   private final String bossRegistryKey;
   private final int entityId;

   public OpenBossScreenPacket(String bossRegistryKey, int entityId) {
      this.bossRegistryKey = bossRegistryKey;
      this.entityId = entityId;
   }

   public OpenBossScreenPacket(FriendlyByteBuf buf) {
      this.bossRegistryKey = buf.readUtf();
      this.entityId = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeUtf(this.bossRegistryKey);
      buf.writeInt(this.entityId);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> TravelopticsClientHelper.openBossScreen(this.bossRegistryKey, this.entityId));
      context.setPacketHandled(true);
      return true;
   }
}
