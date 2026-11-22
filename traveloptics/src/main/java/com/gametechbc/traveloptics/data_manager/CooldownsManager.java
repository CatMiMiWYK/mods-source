package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class CooldownsManager {
   private static final String COOLDOWN_TAG = "Cooldowns";

   public static int getCooldown(ItemStack stack, String abilityKey) {
      if ((!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("Cooldowns")) {
         CompoundTag cooldowns = TOItemData.get(stack).getCompound("Cooldowns");
         return cooldowns.getInt(abilityKey);
      } else {
         return 0;
      }
   }

   public static void setCooldown(ItemStack stack, String abilityKey, int cooldown, int maxCooldown) {
      CompoundTag cooldowns = TOItemData.get(stack).getCompound("Cooldowns");
      cooldowns.putInt(abilityKey, Math.min(cooldown, maxCooldown));
      TOItemData.update(stack, tag -> tag.put("Cooldowns", cooldowns));
   }

   public static void addCooldown(ItemStack stack, String abilityKey, int amount, int maxCooldown) {
      int newCooldown = Math.min(getCooldown(stack, abilityKey) + amount, maxCooldown);
      setCooldown(stack, abilityKey, newCooldown, maxCooldown);
   }

   public static void reduceCooldown(ItemStack stack, String abilityKey, int amount) {
      int newCooldown = Math.max(getCooldown(stack, abilityKey) - amount, 0);
      setCooldown(stack, abilityKey, newCooldown, Integer.MAX_VALUE);
   }

   public static boolean isCooldownActive(ItemStack stack, String abilityKey) {
      return getCooldown(stack, abilityKey) > 0;
   }

   public static void tickCooldown(ItemStack stack) {
      if ((!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("Cooldowns")) {
         CompoundTag cooldowns = TOItemData.get(stack).getCompound("Cooldowns");

         for (String key : cooldowns.getAllKeys()) {
            int newCooldown = Math.max(cooldowns.getInt(key) - 1, 0);
            cooldowns.putInt(key, newCooldown);
         }

         TOItemData.update(stack, tag -> tag.put("Cooldowns", cooldowns));
      }
   }
}
