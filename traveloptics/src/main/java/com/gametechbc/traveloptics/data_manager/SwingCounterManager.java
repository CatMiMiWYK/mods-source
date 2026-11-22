package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.world.item.ItemStack;

public class SwingCounterManager {
   private static final String SWING_COUNTER_TAG = "SwingCounter";

   public static int getSwingCount(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("SwingCounter") ? TOItemData.get(stack).getInt("SwingCounter") : 1;
   }

   public static void setSwingCount(ItemStack stack, int count) {
      TOItemData.update(stack, tag -> tag.putInt("SwingCounter", count));
   }

   public static void incrementSwingCount(ItemStack stack, int maxSwings) {
      int current = getSwingCount(stack);
      setSwingCount(stack, current >= maxSwings ? 1 : current + 1);
   }
}
