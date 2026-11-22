package com.gametechbc.traveloptics.api.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IChanneledMovementItem {
   default float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.7F;
   }
}
