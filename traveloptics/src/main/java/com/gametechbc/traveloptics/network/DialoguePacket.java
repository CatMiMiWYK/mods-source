package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.DialogueOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.gametechbc.traveloptics.network.compat.Context;

public class DialoguePacket {
   private final String characterId;
   private final Component message;
   private final int durationTicks;

   public DialoguePacket(String characterId, Component message, int durationTicks) {
      this.characterId = characterId;
      this.message = message;
      this.durationTicks = durationTicks;
   }

   public DialoguePacket(FriendlyByteBuf buf) {
      this.characterId = buf.readUtf();
      this.message = net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf);
      this.durationTicks = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeUtf(this.characterId);
      net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, this.message);
      buf.writeInt(this.durationTicks);
   }

   public boolean handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> DialogueOverlay.showDialogue(this.characterId, this.message, this.durationTicks));
      return true;
   }
}
