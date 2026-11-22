package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item.TooltipContext;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class WaningTriluneAccordItem extends Item {
   public WaningTriluneAccordItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(Rarity.EPIC));
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.waning_trilune_accord.desc.line1").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("item.traveloptics.waning_trilune_accord.guide").withStyle(ChatFormatting.GRAY));
   }
}
