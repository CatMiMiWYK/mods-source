package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.ChallengeCompleteOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.gametechbc.traveloptics.network.compat.Context;

public class ChallengeCompletePacket {
   private final Component leftWord;
   private final Component rightWord;
   private final int timeTicks;
   private final int accentColor;
   private final int duration;

   public ChallengeCompletePacket(Component leftWord, Component rightWord, int timeTicks, int accentColor, int duration) {
      this.leftWord = leftWord;
      this.rightWord = rightWord;
      this.timeTicks = timeTicks;
      this.accentColor = accentColor;
      this.duration = duration;
   }

   public ChallengeCompletePacket(FriendlyByteBuf buf) {
      this.leftWord = net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf);
      this.rightWord = net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf);
      this.timeTicks = buf.readInt();
      this.accentColor = buf.readInt();
      this.duration = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, this.leftWord);
      net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, this.rightWord);
      buf.writeInt(this.timeTicks);
      buf.writeInt(this.accentColor);
      buf.writeInt(this.duration);
   }

   public boolean handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> ChallengeCompleteOverlay.display(this.leftWord, this.rightWord, this.timeTicks, this.accentColor, this.duration));
      return true;
   }
}
