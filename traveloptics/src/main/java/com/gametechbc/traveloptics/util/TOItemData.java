package com.gametechbc.traveloptics.util;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class TOItemData {
   private TOItemData() {
   }

   public static CompoundTag get(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
   }

   public static void update(ItemStack stack, Consumer<CompoundTag> action) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, action);
   }
}
