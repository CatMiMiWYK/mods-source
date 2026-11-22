package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.entity.misc.lab_computer.LabComputerEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.gametechbc.traveloptics.network.compat.Context;

public class LabComputerVerifyPacket {
   private static final double MAX_INTERACT_DISTANCE_SQR = 144.0;
   private final int entityId;

   public LabComputerVerifyPacket(int entityId) {
      this.entityId = entityId;
   }

   public LabComputerVerifyPacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            Entity entity = player.level().getEntity(this.entityId);
            if (entity instanceof LabComputerEntity computer) {
               if (!(player.distanceToSqr(entity) > 144.0)) {
                  computer.setVerified(true);
               }
            }
         }
      });
      context.setPacketHandled(true);
      return true;
   }
}
