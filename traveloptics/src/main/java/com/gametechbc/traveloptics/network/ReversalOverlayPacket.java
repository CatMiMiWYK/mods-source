package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.overlay.ReversalOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import com.gametechbc.traveloptics.network.compat.Context;

public class ReversalOverlayPacket {
   private final boolean isProjectile;
   private final float damage;
   private final float multiplier;
   private final int hitCount;
   private final boolean showCombo;
   private final boolean isMiss;
   private final int lostStacks;

   public ReversalOverlayPacket(boolean isProjectile, float damage, float multiplier, int hitCount, boolean showCombo) {
      this.isProjectile = isProjectile;
      this.damage = damage;
      this.multiplier = multiplier;
      this.hitCount = hitCount;
      this.showCombo = showCombo;
      this.isMiss = false;
      this.lostStacks = 0;
   }

   public ReversalOverlayPacket(int lostStacks) {
      this.isProjectile = false;
      this.damage = 0.0F;
      this.multiplier = 1.0F;
      this.hitCount = 0;
      this.showCombo = false;
      this.isMiss = true;
      this.lostStacks = lostStacks;
   }

   public ReversalOverlayPacket(FriendlyByteBuf buf) {
      this.isProjectile = buf.readBoolean();
      this.damage = buf.readFloat();
      this.multiplier = buf.readFloat();
      this.hitCount = buf.readInt();
      this.showCombo = buf.readBoolean();
      this.isMiss = buf.readBoolean();
      this.lostStacks = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeBoolean(this.isProjectile);
      buf.writeFloat(this.damage);
      buf.writeFloat(this.multiplier);
      buf.writeInt(this.hitCount);
      buf.writeBoolean(this.showCombo);
      buf.writeBoolean(this.isMiss);
      buf.writeInt(this.lostStacks);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> {
         if (this.isMiss) {
            ReversalOverlay.triggerMissEffect(this.lostStacks);
         } else {
            ReversalOverlay.triggerEffect(this.isProjectile, this.damage, this.multiplier, this.hitCount, this.showCombo);
         }
      });
      context.setPacketHandled(true);
      return true;
   }
}
