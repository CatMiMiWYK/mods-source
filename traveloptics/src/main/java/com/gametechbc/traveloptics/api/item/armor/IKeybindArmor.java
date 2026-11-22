package com.gametechbc.traveloptics.api.item.armor;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IKeybindArmor {
   void onKeyPacket(Player var1, ItemStack var2, int var3);

   default void onKeyReleased(Player player, ItemStack itemStack, int type) {
   }
}
