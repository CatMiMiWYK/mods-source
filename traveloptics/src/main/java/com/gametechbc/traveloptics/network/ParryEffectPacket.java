package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.shaders.ParryImpactHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class ParryEffectPacket {
   private final int comboStacks;
   private final boolean maxStacks;

   public ParryEffectPacket() {
      this(0, false);
   }

   public ParryEffectPacket(int comboStacks, boolean maxStacks) {
      this.comboStacks = comboStacks;
      this.maxStacks = maxStacks;
   }

   public ParryEffectPacket(FriendlyByteBuf buf) {
      this.comboStacks = buf.readVarInt();
      this.maxStacks = buf.readBoolean();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeVarInt(this.comboStacks);
      buf.writeBoolean(this.maxStacks);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> ParryImpactHandler.triggerParryEffect(this.comboStacks, this.maxStacks));
      context.setPacketHandled(true);
      return true;
   }
}
