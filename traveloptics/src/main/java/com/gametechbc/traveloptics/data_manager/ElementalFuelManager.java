package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class ElementalFuelManager {
   public static final int MAX_FUEL = 100;
   private static final String FUEL_TAG = "TO_ElementalFuel";
   private static final String FIRE_TAG = "Fire";
   private static final String NATURE_TAG = "Nature";
   private static final String AQUA_TAG = "Aqua";
   private static final String LUNA_TAG = "Luna";

   public static int getFire(ItemStack stack) {
      return getFuel(stack, "Fire");
   }

   public static int getNature(ItemStack stack) {
      return getFuel(stack, "Nature");
   }

   public static int getAqua(ItemStack stack) {
      return getFuel(stack, "Aqua");
   }

   public static int getLuna(ItemStack stack) {
      return getFuel(stack, "Luna");
   }

   public static int getTotal(ItemStack stack) {
      return getFire(stack) + getNature(stack) + getAqua(stack) + getLuna(stack);
   }

   public static void setFire(ItemStack stack, int value) {
      setFuel(stack, "Fire", value);
   }

   public static void setNature(ItemStack stack, int value) {
      setFuel(stack, "Nature", value);
   }

   public static void setAqua(ItemStack stack, int value) {
      setFuel(stack, "Aqua", value);
   }

   public static void setLuna(ItemStack stack, int value) {
      setFuel(stack, "Luna", value);
   }

   public static boolean addFire(ItemStack stack, int amount) {
      return addFuel(stack, "Fire", amount);
   }

   public static boolean addNature(ItemStack stack, int amount) {
      return addFuel(stack, "Nature", amount);
   }

   public static boolean addAqua(ItemStack stack, int amount) {
      return addFuel(stack, "Aqua", amount);
   }

   public static boolean addLuna(ItemStack stack, int amount) {
      return addFuel(stack, "Luna", amount);
   }

   public static void removeFire(ItemStack stack, int amount) {
      removeFuel(stack, "Fire", amount);
   }

   public static void removeNature(ItemStack stack, int amount) {
      removeFuel(stack, "Nature", amount);
   }

   public static void removeAqua(ItemStack stack, int amount) {
      removeFuel(stack, "Aqua", amount);
   }

   public static void removeLuna(ItemStack stack, int amount) {
      removeFuel(stack, "Luna", amount);
   }

   public static boolean isFull(ItemStack stack, String element) {
      return getFuel(stack, element) >= 100;
   }

   public static boolean isEmpty(ItemStack stack, String element) {
      return getFuel(stack, element) <= 0;
   }

   public static boolean hasAnyFuel(ItemStack stack) {
      return getTotal(stack) > 0;
   }

   public static void clearAll(ItemStack stack) {
      CompoundTag tag = TOItemData.get(stack).getCompound("TO_ElementalFuel");
      tag.putInt("Fire", 0);
      tag.putInt("Nature", 0);
      tag.putInt("Aqua", 0);
      tag.putInt("Luna", 0);
      TOItemData.update(stack, t -> t.put("TO_ElementalFuel", tag));
   }

   private static int getFuel(ItemStack stack, String key) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("TO_ElementalFuel") ? TOItemData.get(stack).getCompound("TO_ElementalFuel").getInt(key) : 0;
   }

   private static void setFuel(ItemStack stack, String key, int value) {
      int capped = Math.max(0, Math.min(value, 100));
      CompoundTag tag = TOItemData.get(stack).getCompound("TO_ElementalFuel");
      tag.putInt(key, capped);
      TOItemData.update(stack, t -> t.put("TO_ElementalFuel", tag));
   }

   private static boolean addFuel(ItemStack stack, String key, int amount) {
      int current = getFuel(stack, key);
      if (current >= 100) {
         return false;
      } else {
         int newValue = Math.min(current + amount, 100);
         setFuel(stack, key, newValue);
         return true;
      }
   }

   private static void removeFuel(ItemStack stack, String key, int amount) {
      int current = getFuel(stack, key);
      setFuel(stack, key, Math.max(0, current - amount));
   }
}
