package com.gametechbc.traveloptics.network;

import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.gametechbc.traveloptics.network.compat.Context;

public class ArmorKeyPacket {
   public int equipmentSlot;
   public int playerId;
   public int type;
   public boolean released;

   public ArmorKeyPacket(int equipmentSlot, int playerId, int type) {
      this(equipmentSlot, playerId, type, false);
   }

   public ArmorKeyPacket(int equipmentSlot, int playerId, int type, boolean released) {
      this.equipmentSlot = equipmentSlot;
      this.playerId = playerId;
      this.type = type;
      this.released = released;
   }

   public ArmorKeyPacket(FriendlyByteBuf buf) {
      this.equipmentSlot = buf.readInt();
      this.playerId = buf.readInt();
      this.type = buf.readInt();
      this.released = buf.readBoolean();
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.equipmentSlot);
      buf.writeInt(this.playerId);
      buf.writeInt(this.type);
      buf.writeBoolean(this.released);
   }

   public void handle(Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         Player player = context.get().getSender();
         if (player != null) {
            EquipmentSlot slot = EquipmentSlot.values()[Mth.clamp(this.equipmentSlot, 0, EquipmentSlot.values().length - 1)];
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof IKeybindArmor armor) {
               if (this.released) {
                  armor.onKeyReleased(player, stack, this.type);
               } else {
                  armor.onKeyPacket(player, stack, this.type);
               }
            }
         }
      });
      context.get().setPacketHandled(true);
   }
}
