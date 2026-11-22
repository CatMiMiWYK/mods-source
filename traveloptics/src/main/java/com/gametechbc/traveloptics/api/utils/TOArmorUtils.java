package com.gametechbc.traveloptics.api.utils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;

public class TOArmorUtils {
   public static boolean isWearingFullSet(Player player, Class<? extends ArmorItem> armorClass) {
      return isWearingArmorPiece(player, Type.HELMET, armorClass)
         && isWearingArmorPiece(player, Type.CHESTPLATE, armorClass)
         && isWearingArmorPiece(player, Type.LEGGINGS, armorClass)
         && isWearingArmorPiece(player, Type.BOOTS, armorClass);
   }

   private static boolean isWearingArmorPiece(Player player, Type armorType, Class<? extends ArmorItem> armorClass) {
      Item itemInSlot = player.getItemBySlot(armorType.getSlot()).getItem();
      return armorClass.isInstance(itemInSlot);
   }

   public static boolean isWearingHalfSet(Player player, Class<? extends ArmorItem> armorClass) {
      int count = 0;

      for (Type type : Type.values()) {
         if (isWearingArmorPiece(player, type, armorClass)) {
            count++;
         }
      }

      return count >= 2;
   }

   public static int getArmorPieceCount(Player player, Class<? extends ArmorItem> armorClass) {
      int count = 0;

      for (Type type : Type.values()) {
         if (isWearingArmorPiece(player, type, armorClass)) {
            count++;
         }
      }

      return count;
   }

   public static boolean hasAnyArmor(Player player) {
      for (Type type : Type.values()) {
         if (!player.getItemBySlot(type.getSlot()).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static void repairAllArmor(Player player) {
      for (Type type : Type.values()) {
         ItemStack stack = player.getItemBySlot(type.getSlot());
         if (!stack.isEmpty() && stack.isDamageableItem()) {
            stack.setDamageValue(0);
         }
      }
   }

   public static void damageAllArmor(Player player, int damage) {
      for (Type type : Type.values()) {
         ItemStack stack = player.getItemBySlot(type.getSlot());
         if (!stack.isEmpty() && stack.isDamageableItem()) {
            stack.hurtAndBreak(damage, player, type.getSlot());
         }
      }
   }
}
