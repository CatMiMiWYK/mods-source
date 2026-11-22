package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SoulApexManager {
   private static final String SOUL_APEX_TAG = "SoulApexCount";
   private static final int MAX_SOUL_APEX = 5;

   public static int getSoulApexCount(ItemStack stack) {
      CompoundTag tag = TOItemData.get(stack);
      return tag.getInt("SoulApexCount");
   }

   public static void setSoulApexCount(ItemStack stack, int count) {
      CompoundTag tag = TOItemData.get(stack);
      int clampedCount = Math.max(0, Math.min(count, 5));
      tag.putInt("SoulApexCount", clampedCount);
   }

   public static void addSoulApex(ItemStack stack, Player player, int amount) {
      int currentCount = getSoulApexCount(stack);
      int newCount = Math.min(currentCount + amount, 5);
      setSoulApexCount(stack, newCount);
      player.displayClientMessage(Component.literal("◈ Soul Apex: " + newCount + "/5").withStyle(ChatFormatting.LIGHT_PURPLE), true);
   }

   public static void removeSoulApex(ItemStack stack, Player player, int amount) {
      int currentCount = getSoulApexCount(stack);
      int newCount = Math.max(currentCount - amount, 0);
      setSoulApexCount(stack, newCount);
      player.displayClientMessage(Component.literal("◈ Soul Apex: " + newCount + "/5").withStyle(ChatFormatting.LIGHT_PURPLE), true);
   }

   public static boolean hasMaxSoulApex(ItemStack stack) {
      return getSoulApexCount(stack) >= 5;
   }

   public static boolean hasSoulApex(ItemStack stack, int required) {
      return getSoulApexCount(stack) >= required;
   }

   public static int getMaxSoulApex() {
      return 5;
   }
}
