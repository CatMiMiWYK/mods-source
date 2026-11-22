package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.LetterboxOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class LetterboxPacket {
   private final int intro;
   private final int hold;
   private final int outro;
   private final float fill;
   private final boolean hide;

   public LetterboxPacket(int intro, int hold, int outro, float fill) {
      this.intro = intro;
      this.hold = hold;
      this.outro = outro;
      this.fill = fill;
      this.hide = false;
   }

   public LetterboxPacket(boolean hide) {
      this.intro = 0;
      this.hold = 0;
      this.outro = 0;
      this.fill = 0.0F;
      this.hide = hide;
   }

   public LetterboxPacket(FriendlyByteBuf buf) {
      this.hide = buf.readBoolean();
      this.intro = buf.readInt();
      this.hold = buf.readInt();
      this.outro = buf.readInt();
      this.fill = buf.readFloat();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeBoolean(this.hide);
      buf.writeInt(this.intro);
      buf.writeInt(this.hold);
      buf.writeInt(this.outro);
      buf.writeFloat(this.fill);
   }

   public boolean handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> {
         if (this.hide) {
            LetterboxOverlay.hide();
         } else {
            LetterboxOverlay.show(this.intro, this.hold, this.outro, this.fill);
         }
      });
      return true;
   }
}
