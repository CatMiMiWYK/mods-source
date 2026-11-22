package com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.flames_of_eldritch.evo_two.FlamesOfEldritchLevelTwoRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class FlamesOfEldritchLevelTwoItem extends FlamesOfEldritchLevelOneItem {
   public FlamesOfEldritchLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getProcChance() {
      return 0.6F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_two").withStyle(ChatFormatting.YELLOW));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip3"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new FlamesOfEldritchLevelTwoRenderer();
   }
}
