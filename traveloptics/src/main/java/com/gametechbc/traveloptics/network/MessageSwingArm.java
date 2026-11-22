package com.gametechbc.traveloptics.network;

import com.github.L_Ender.cataclysm.items.ILeftClick;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.gametechbc.traveloptics.network.compat.Context;

public class MessageSwingArm {
   public static final MessageSwingArm INSTANCE = new MessageSwingArm();

   private MessageSwingArm() {
   }

   public MessageSwingArm(FriendlyByteBuf buf) {
   }

   public void toBytes(FriendlyByteBuf buf) {
   }

   public static MessageSwingArm read(FriendlyByteBuf buf) {
      return new MessageSwingArm(buf);
   }

   public static void write(MessageSwingArm message, FriendlyByteBuf buf) {
      message.toBytes(buf);
   }

   public void handle(Supplier<Context> context) {
      context.get().setPacketHandled(true);
      context.get().enqueueWork(() -> {
         Player player = context.get().getSender();
         if (player != null) {
            ItemStack leftItem = player.getItemInHand(InteractionHand.OFF_HAND);
            ItemStack rightItem = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (leftItem.getItem() instanceof ILeftClick) {
               ((ILeftClick)leftItem.getItem()).onLeftClick(leftItem, player);
            }

            if (rightItem.getItem() instanceof ILeftClick) {
               ((ILeftClick)rightItem.getItem()).onLeftClick(rightItem, player);
            }
         }
      });
   }

   public static class Handler {
      public static void handle(MessageSwingArm message, Supplier<Context> context) {
         message.handle(context);
      }
   }
}
