package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.BossMessageOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.gametechbc.traveloptics.network.compat.Context;

public class BossMessagePacket {
   private final Component message;
   private final int backgroundColor;
   private final int duration;
   private final boolean refresh;
   private final boolean forceIntroAnimation;

   public BossMessagePacket(Component message, int backgroundColor, int duration, boolean refresh, boolean forceIntroAnimation) {
      this.message = message;
      this.backgroundColor = backgroundColor;
      this.duration = duration;
      this.refresh = refresh;
      this.forceIntroAnimation = forceIntroAnimation;
   }

   public BossMessagePacket(FriendlyByteBuf buf) {
      this.message = net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf);
      this.backgroundColor = buf.readInt();
      this.duration = buf.readInt();
      this.refresh = buf.readBoolean();
      this.forceIntroAnimation = buf.readBoolean();
   }

   public void toBytes(FriendlyByteBuf buf) {
      net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, this.message);
      buf.writeInt(this.backgroundColor);
      buf.writeInt(this.duration);
      buf.writeBoolean(this.refresh);
      buf.writeBoolean(this.forceIntroAnimation);
   }

   public boolean handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> BossMessageOverlay.displayMessage(this.message, this.backgroundColor, this.duration, this.refresh, this.forceIntroAnimation));
      return true;
   }
}
