package com.inolia_zaicek.more_mod_tetra.Util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class MMTItemTagHelper {
   private MMTItemTagHelper() {
   }

   public static CompoundTag getOrCreateTag(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      if (data == null) {
         CompoundTag tag = new CompoundTag();
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
         data = stack.get(DataComponents.CUSTOM_DATA);
      }
      return data == null ? new CompoundTag() : data.getUnsafe();
   }

   public static CompoundTag getTag(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data == null ? null : data.getUnsafe();
   }
}
