package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.SpectralBlinkOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class SpectralBlinkTeleportPacket {
   public SpectralBlinkTeleportPacket() {
   }

   public SpectralBlinkTeleportPacket(FriendlyByteBuf buf) {
   }

   public void toBytes(FriendlyByteBuf buf) {
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(SpectralBlinkOverlay::triggerEffect);
      context.setPacketHandled(true);
      return true;
   }
}
