package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class CatalyticFireGelItem extends Item {
   public CatalyticFireGelItem() {
      super(new Properties().stacksTo(64).rarity(TravelopticsItems.RARITY_TECTONIC));
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.catalytic_gel.desc.line1").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("item.traveloptics.catalytic_gel.guide").withStyle(ChatFormatting.GRAY));
   }
}
