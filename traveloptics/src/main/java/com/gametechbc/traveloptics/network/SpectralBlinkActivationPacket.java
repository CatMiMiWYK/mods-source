package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.SpectralBlinkActivationOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class SpectralBlinkActivationPacket {
   public SpectralBlinkActivationPacket() {
   }

   public SpectralBlinkActivationPacket(FriendlyByteBuf buf) {
   }

   public void toBytes(FriendlyByteBuf buf) {
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(SpectralBlinkActivationOverlay::triggerEffect);
      context.setPacketHandled(true);
      return true;
   }
}
