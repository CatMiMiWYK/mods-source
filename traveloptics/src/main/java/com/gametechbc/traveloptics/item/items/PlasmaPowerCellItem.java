package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class PlasmaPowerCellItem extends Item {
   public PlasmaPowerCellItem() {
      super(new Properties().stacksTo(64).rarity(TravelopticsItems.RARITY_MECHANIZED));
   }

   private String getNativeSupportedText() {
      List<String> deviceNames = new ArrayList<>();
      this.addItemName(deviceNames, (Item)TravelopticsItems.MECHANIZED_WRAITHBLADE.get());
      return String.join(", ", deviceNames);
   }

   private String getPartiallySupportedText() {
      List<String> deviceNames = new ArrayList<>();
      this.addItemName(deviceNames, (Item)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_HELMET.get());
      this.addItemName(deviceNames, (Item)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_CHESTPLATE.get());
      this.addItemName(deviceNames, (Item)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_LEGGINGS.get());
      this.addItemName(deviceNames, (Item)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_BOOTS.get());
      return String.join(", ", deviceNames);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      if (!Screen.hasShiftDown()) {
         tooltip.add(Component.translatable("item.traveloptics.plasma_power_cell.desc").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.translatable("item.traveloptics.plasma_power_cell.desc4").withStyle(ChatFormatting.DARK_GRAY));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.plasma_power_cell.desc").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.plasma_power_cell.desc2").withStyle(ChatFormatting.GOLD));
         tooltip.add(Component.literal("→ " + this.getNativeSupportedText()).withStyle(ChatFormatting.GRAY));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.plasma_power_cell.desc3").withStyle(ChatFormatting.GOLD));
         tooltip.add(Component.literal("→ " + this.getPartiallySupportedText()).withStyle(ChatFormatting.GRAY));
      }
   }

   private void addItemName(List<String> nameList, Item item) {
      if (item != null) {
         try {
            String itemName = item.getDescription().getString();
            nameList.add(itemName);
         } catch (Exception var4) {
            System.err.println("Error getting item name: " + var4.getMessage());
         }
      }
   }
}
