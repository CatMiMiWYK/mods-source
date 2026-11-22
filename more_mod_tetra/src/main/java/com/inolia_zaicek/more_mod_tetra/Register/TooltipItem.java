package com.inolia_zaicek.more_mod_tetra.Register;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class TooltipItem extends Item {
   public TooltipItem(Properties properties) {
      super(properties);
   }

   protected String getTooltipItemName() {
      return BuiltInRegistries.ITEM.getKey(this).getPath();
   }

   public void appendHoverText(ItemStack pStack, Item.TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
      String itemName = this.getTooltipItemName();
      pTooltipComponents.add(
         Component.translatable("tooltip.more_mod_tetra." + itemName + ".text").withStyle(style -> style.withColor(TextColor.fromRgb(10526880)))
      );
      super.appendHoverText(pStack, pContext, pTooltipComponents, pIsAdvanced);
   }
}
