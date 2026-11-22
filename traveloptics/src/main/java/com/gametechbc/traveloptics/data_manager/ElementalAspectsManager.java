package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class ElementalAspectsManager {
   public static final int MAX_PER_ELEMENT = 25;
   private static final String ASPECTS_TAG = "TO_ElementalAspects";
   private static final String FIRE_TAG = "Fire";
   private static final String NATURE_TAG = "Nature";
   private static final String AQUA_TAG = "Aqua";
   private static final String LUNA_TAG = "Luna";
   private static final Random RANDOM = new Random();

   public static int getFire(ItemStack stack) {
      return getAspect(stack, "Fire");
   }

   public static int getNature(ItemStack stack) {
      return getAspect(stack, "Nature");
   }

   public static int getAqua(ItemStack stack) {
      return getAspect(stack, "Aqua");
   }

   public static int getLuna(ItemStack stack) {
      return getAspect(stack, "Luna");
   }

   public static int getTotal(ItemStack stack) {
      return getFire(stack) + getNature(stack) + getAqua(stack) + getLuna(stack);
   }

   public static boolean hasAnyAspect(ItemStack stack) {
      return getTotal(stack) > 0;
   }

   public static boolean isElementFull(ItemStack stack, String element) {
      return getAspect(stack, element) >= 25;
   }

   public static void setFire(ItemStack stack, int value) {
      setAspect(stack, "Fire", value);
   }

   public static void setNature(ItemStack stack, int value) {
      setAspect(stack, "Nature", value);
   }

   public static void setAqua(ItemStack stack, int value) {
      setAspect(stack, "Aqua", value);
   }

   public static void setLuna(ItemStack stack, int value) {
      setAspect(stack, "Luna", value);
   }

   public static boolean addFire(ItemStack stack, int amount) {
      return addAspect(stack, "Fire", amount);
   }

   public static boolean addNature(ItemStack stack, int amount) {
      return addAspect(stack, "Nature", amount);
   }

   public static boolean addAqua(ItemStack stack, int amount) {
      return addAspect(stack, "Aqua", amount);
   }

   public static boolean addLuna(ItemStack stack, int amount) {
      return addAspect(stack, "Luna", amount);
   }

   public static void removeFire(ItemStack stack, int amount) {
      removeAspect(stack, "Fire", amount);
   }

   public static void removeNature(ItemStack stack, int amount) {
      removeAspect(stack, "Nature", amount);
   }

   public static void removeAqua(ItemStack stack, int amount) {
      removeAspect(stack, "Aqua", amount);
   }

   public static void removeLuna(ItemStack stack, int amount) {
      removeAspect(stack, "Luna", amount);
   }

   public static void clearAll(ItemStack stack) {
      CompoundTag aspects = TOItemData.get(stack).getCompound("TO_ElementalAspects");
      aspects.putInt("Fire", 0);
      aspects.putInt("Nature", 0);
      aspects.putInt("Aqua", 0);
      aspects.putInt("Luna", 0);
      TOItemData.update(stack, tag -> tag.put("TO_ElementalAspects", aspects));
   }

   public static boolean addRandomAspect(ItemStack stack, int amount) {
      List<String> available = new ArrayList<>();
      if (!isElementFull(stack, "Fire")) {
         available.add("Fire");
      }

      if (!isElementFull(stack, "Nature")) {
         available.add("Nature");
      }

      if (!isElementFull(stack, "Aqua")) {
         available.add("Aqua");
      }

      if (!isElementFull(stack, "Luna")) {
         available.add("Luna");
      }

      if (available.isEmpty()) {
         return false;
      } else {
         Collections.shuffle(available, RANDOM);
         String chosen = available.get(0);
         return addAspect(stack, chosen, amount);
      }
   }

   private static int getAspect(ItemStack stack, String key) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("TO_ElementalAspects") ? TOItemData.get(stack).getCompound("TO_ElementalAspects").getInt(key) : 0;
   }

   private static void setAspect(ItemStack stack, String key, int value) {
      int capped = Math.max(0, Math.min(value, 25));
      CompoundTag aspects = TOItemData.get(stack).getCompound("TO_ElementalAspects");
      aspects.putInt(key, capped);
      TOItemData.update(stack, tag -> tag.put("TO_ElementalAspects", aspects));
   }

   private static boolean addAspect(ItemStack stack, String key, int amount) {
      int current = getAspect(stack, key);
      if (current >= 25) {
         return false;
      } else {
         int newValue = Math.min(current + amount, 25);
         setAspect(stack, key, newValue);
         return true;
      }
   }

   private static void removeAspect(ItemStack stack, String key, int amount) {
      int current = getAspect(stack, key);
      setAspect(stack, key, Math.max(0, current - amount));
   }
}
