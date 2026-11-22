package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.BossBreakHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class BossBreakPacket {
   private final float intensity;

   public BossBreakPacket(float intensity) {
      this.intensity = intensity;
   }

   public BossBreakPacket(FriendlyByteBuf buf) {
      this.intensity = buf.readFloat();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeFloat(this.intensity);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> BossBreakHandler.triggerBreakEffect(this.intensity));
      context.setPacketHandled(true);
      return true;
   }
}
