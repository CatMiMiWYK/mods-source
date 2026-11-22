package com.gametechbc.traveloptics.setup;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class TremorzillaRewardHandler {
   private static final String REWARD_TAG = "TitanlordScepterGiven";

   @SubscribeEvent
   public static void onEntityInteracted(EntityInteractSpecific event) {
      if (event.getTarget() instanceof TamableAnimal tameableAnimal) {
         Player player = event.getEntity() instanceof Player ? event.getEntity() : null;
         if (player == null || !"alexscavesup:tremorzilla".equals(EntityType.getKey(tameableAnimal.getType()).toString())) {
            return;
         }

         ItemStack heldItem = player.getMainHandItem();
         if (heldItem.getItem() != TravelopticsItems.TREMOR_CORE.get()) {
            return;
         }

         CompoundTag entityData = tameableAnimal.getPersistentData();
         if (tameableAnimal.isBaby() && !tameableAnimal.isTame()) {
            if (player.level().isClientSide()) {
               player.displayClientMessage(Component.literal("This Tremorzilla needs to be tamed first!"), true);
            }

            return;
         }

         if (tameableAnimal.isBaby() && entityData.getBoolean("TitanlordScepterGiven")) {
            if (player.level().isClientSide()) {
               player.displayClientMessage(Component.literal("The reward has already been given to this Tremorzilla!"), true);
            }

            return;
         }

         if (tameableAnimal.isBaby()
            && tameableAnimal.isTame()
            && tameableAnimal.getOwner() instanceof Player
            && !entityData.getBoolean("TitanlordScepterGiven")) {
            if (!player.level().isClientSide()) {
               entityData.putBoolean("TitanlordScepterGiven", true);
               int slotIndex = player.getInventory().selected;
               heldItem.shrink(1);
               ItemStack rewardItem = new ItemStack((ItemLike)TravelopticsItems.TITANLORD_SCEPTER.get(), 1);
               if (player.getInventory().getItem(slotIndex).isEmpty()) {
                  player.getInventory().setItem(slotIndex, rewardItem);
               } else {
                  boolean addedToInventory = player.addItem(rewardItem);
                  if (!addedToInventory) {
                     Level level = player.level();
                     level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY(), player.getZ(), rewardItem));
                  }
               }
            } else {
               player.displayClientMessage(Component.literal("You have been rewarded with the Titanlord Scepter!"), true);
            }
         }
      }
   }
}
