package com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.trident_of_the_eternal_maelstrom.EternalMaelstromTridentItemRenderer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TridentOfTheEternalMaelstromLevelOneItem extends TridentOfTheEternalMaelstromItem {
   private static ItemDisplayContext transformType;

   public TridentOfTheEternalMaelstromLevelOneItem(Properties properties) {
      super(properties);
   }

   @Override
   protected float getAoeDamageMultiplier() {
      return 0.75F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip2"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_one.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @Override
   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new EternalMaelstromTridentItemRenderer();
   }
}
