package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class SwitchManager {
   private static final String SWITCHES_TAG = "SwitchStates";

   public static boolean isEnabled(ItemStack stack, String switchKey) {
      if ((!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("SwitchStates")) {
         CompoundTag switches = TOItemData.get(stack).getCompound("SwitchStates");
         return switches.getBoolean(switchKey);
      } else {
         return false;
      }
   }

   public static void setSwitch(ItemStack stack, String switchKey, boolean state) {
      CompoundTag switches = TOItemData.get(stack).getCompound("SwitchStates");
      switches.putBoolean(switchKey, state);
      TOItemData.update(stack, tag -> tag.put("SwitchStates", switches));
   }

   public static void toggleSwitch(ItemStack stack, String switchKey) {
      setSwitch(stack, switchKey, !isEnabled(stack, switchKey));
   }
}
