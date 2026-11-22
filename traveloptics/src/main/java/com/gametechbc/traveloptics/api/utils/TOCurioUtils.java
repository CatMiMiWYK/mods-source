package com.gametechbc.traveloptics.api.utils;

import com.gametechbc.traveloptics.api.item.AdvancedEchoCurioLegacy;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

public class TOCurioUtils {
   public static boolean getWearingCurio(LivingEntity entity, Item curioItem) {
      return CuriosApi.getCuriosInventory(entity).map(curios -> !curios.findCurios(item -> item != null && item.is(curioItem)).isEmpty()).orElse(false);
   }

   public static boolean getAdvancedEchoCurios(LivingEntity entity) {
      return CuriosApi.getCuriosInventory(entity)
         .map(curios -> !curios.findCurios(item -> item != null && item.getItem() instanceof AdvancedEchoCurioLegacy).isEmpty())
         .orElse(false);
   }

   public static Optional<ItemStack> getCurioFromSlot(LivingEntity entity, String slotType) {
      return CuriosApi.getCuriosInventory(entity)
         .flatMap(curiosItemHandler -> Optional.ofNullable(curiosItemHandler.getCurios().get(slotType)))
         .flatMap(stacksHandler -> {
            for (int i = 0; i < stacksHandler.getStacks().getSlots(); i++) {
               ItemStack stack = stacksHandler.getStacks().getStackInSlot(i);
               if (!stack.isEmpty()) {
                  return Optional.of(stack);
               }
            }

            return Optional.empty();
         });
   }

   public static boolean isItemInCurioSlot(LivingEntity entity, Item item, String slotType) {
      return getCurioFromSlot(entity, slotType).map(stack -> stack.getItem() == item).orElse(false);
   }

   public static Optional<ItemStack> getCurioFromSlotIndex(LivingEntity entity, String slotType, int slotIndex) {
      return CuriosApi.getCuriosInventory(entity)
         .flatMap(curiosItemHandler -> Optional.ofNullable(curiosItemHandler.getCurios().get(slotType)))
         .flatMap(stacksHandler -> {
            if (slotIndex >= 0 && slotIndex < stacksHandler.getStacks().getSlots()) {
               ItemStack stack = stacksHandler.getStacks().getStackInSlot(slotIndex);
               return !stack.isEmpty() ? Optional.of(stack) : Optional.empty();
            } else {
               return Optional.empty();
            }
         });
   }

   public static boolean isItemInCurioSlotIndex(LivingEntity entity, Item item, String slotType, int slotIndex) {
      return getCurioFromSlotIndex(entity, slotType, slotIndex).map(stack -> stack.getItem() == item).orElse(false);
   }
}
