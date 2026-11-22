package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.world.item.ItemStack;

public class CooldownManager {
   public static int getCooldown(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("Cooldown") ? TOItemData.get(stack).getInt("Cooldown") : 0;
   }

   public static void setCooldown(ItemStack stack, int cooldown, int maxCooldown) {
      int cappedCooldown = Math.min(cooldown, maxCooldown);
      TOItemData.update(stack, tag -> tag.putInt("Cooldown", cappedCooldown));
   }

   public static void addCooldown(ItemStack stack, int amount, int maxCooldown) {
      int currentCooldown = getCooldown(stack);
      int newCooldown = Math.min(currentCooldown + amount, maxCooldown);
      setCooldown(stack, newCooldown, maxCooldown);
   }

   public static void reduceCooldown(ItemStack stack, int amount) {
      int currentCooldown = getCooldown(stack);
      int newCooldown = Math.max(currentCooldown - amount, 0);
      setCooldown(stack, newCooldown, Integer.MAX_VALUE);
   }

   public static boolean isCooldownActive(ItemStack stack) {
      return getCooldown(stack) > 0;
   }

   public static void tickCooldown(ItemStack stack) {
      if (isCooldownActive(stack)) {
         reduceCooldown(stack, 1);
      }
   }
}
