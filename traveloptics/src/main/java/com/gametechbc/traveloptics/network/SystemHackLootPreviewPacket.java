package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import com.gametechbc.traveloptics.network.compat.Context;

public class SystemHackLootPreviewPacket {
   private final int entityId;
   private final Map<String, List<ItemStack>> previews;

   public SystemHackLootPreviewPacket(int entityId, Map<String, List<ItemStack>> previews) {
      this.entityId = entityId;
      this.previews = previews;
   }

   public SystemHackLootPreviewPacket(FriendlyByteBuf buf) {
      this.entityId = buf.readInt();
      int levelCount = buf.readVarInt();
      Map<String, List<ItemStack>> read = new LinkedHashMap<>();

      for (int i = 0; i < levelCount; i++) {
         String levelId = buf.readUtf();
         int itemCount = Math.min(buf.readVarInt(), 256);
         List<ItemStack> items = new ArrayList<>(itemCount);

         for (int item = 0; item < itemCount; item++) {
            items.add(
               ItemStack.STREAM_CODEC.decode((net.minecraft.network.RegistryFriendlyByteBuf)buf)
            );
         }

         read.put(levelId, items);
      }

      this.previews = read;
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.entityId);
      buf.writeVarInt(this.previews.size());

      for (Entry<String, List<ItemStack>> entry : this.previews.entrySet()) {
         buf.writeUtf(entry.getKey());
         List<ItemStack> items = entry.getValue();
         int count = Math.min(items.size(), 256);
         buf.writeVarInt(count);

         for (int i = 0; i < count; i++) {
            ItemStack.STREAM_CODEC.encode((net.minecraft.network.RegistryFriendlyByteBuf)buf, items.get(i));
         }
      }
   }

   public boolean handle(Supplier<Context> supplier) {
      Context context = supplier.get();
      context.enqueueWork(() -> {
         if (net.neoforged.fml.loading.FMLLoader.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            SystemHackClientData.acceptLootPreviews(this.entityId, this.previews);
         }
      });
      context.setPacketHandled(true);
      return true;
   }
}
