package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.world.item.ItemStack;

public class WeaponFormManager {
   private static final String FORM_NBT_TAG = "WeaponForm";

   public static int getForm(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("WeaponForm") ? TOItemData.get(stack).getInt("WeaponForm") : 0;
   }

   public static void setForm(ItemStack stack, int form, int maxForms) {
      int cappedForm = Math.max(0, Math.min(form, maxForms - 1));
      TOItemData.update(stack, tag -> tag.putInt("WeaponForm", cappedForm));
   }

   public static void cycleForm(ItemStack stack, int maxForms) {
      int currentForm = getForm(stack);
      int newForm = (currentForm + 1) % maxForms;
      setForm(stack, newForm, maxForms);
   }

   public static int getManifestation(ItemStack stack) {
      return getForm(stack);
   }
}
