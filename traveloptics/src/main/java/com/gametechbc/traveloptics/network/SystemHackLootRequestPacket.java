package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack.SystemHackLevels;
import com.gametechbc.traveloptics.api.system_hack.ISystemHackProgressEntity;
import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.util.LootTableFlattener;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import com.gametechbc.traveloptics.network.compat.Context;

public class SystemHackLootRequestPacket {
   private static final double MAX_INTERACT_DISTANCE_SQR = 144.0;
   private final int entityId;

   public SystemHackLootRequestPacket(int entityId) {
      this.entityId = entityId;
   }

   public SystemHackLootRequestPacket(FriendlyByteBuf buf) {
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
            if (entity instanceof ISystemHackProgressEntity terminal) {
               if (!(player.distanceToSqr(entity) > 144.0)) {
                  Map<String, List<ItemStack>> previews = new LinkedHashMap<>();

                  for (SystemHackLevel level : SystemHackLevels.all()) {
                     ResourceLocation table = terminal.getHackRewardTable(level);
                     if (table != null) {
                        List<ItemStack> items = LootTableFlattener.flatten(player, table);
                        if (!items.isEmpty()) {
                           previews.put(level.id(), items);
                        }
                     }
                  }

                  TravelopticsMessages.sendToPlayer(new SystemHackLootPreviewPacket(this.entityId, previews), player);
               }
            }
         }
      });
      context.setPacketHandled(true);
      return true;
   }
}
