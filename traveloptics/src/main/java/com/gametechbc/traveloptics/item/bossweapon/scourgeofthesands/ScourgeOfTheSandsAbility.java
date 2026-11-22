package com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.weapons.BaseWeaponAbility;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ScourgeOfTheSandsAbility extends BaseWeaponAbility {
   private static final int FORM_SANDSTORM = 0;
   private static final int FORM_BASE = 1;

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker, int type) {
      return true;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand, ItemStack stack, int type) {
      return InteractionResultHolder.pass(stack);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag, int type) {
      if (type == 0) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_zero").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip1"));
         if (Screen.hasShiftDown()) {
            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_one.inactive.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_two.inactive.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_three.inactive.tooltip"));
         } else {
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         }

         tooltip.add(Component.literal(""));
      }

      if (type == 1) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_one").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip2"));
         if (Screen.hasShiftDown()) {
            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_one.active.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_two.inactive.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_three.inactive.tooltip"));
         } else {
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_one.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         }

         tooltip.add(Component.literal(""));
      }

      if (type == 2) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_two").withStyle(ChatFormatting.YELLOW));
         int currentForm = WeaponFormManager.getForm(stack);
         if (currentForm == 0) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation0").withStyle(ChatFormatting.LIGHT_PURPLE));
         } else if (currentForm == 1) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation1").withStyle(ChatFormatting.LIGHT_PURPLE));
         }

         if (currentForm == 0) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip5"));
         } else if (currentForm == 1) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip3"));
         }

         if (Screen.hasShiftDown()) {
            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_one.active.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_two.active.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_three.inactive.tooltip"));
         } else {
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         }

         tooltip.add(Component.literal(""));
      }

      if (type == 3) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip").withStyle(ChatFormatting.DARK_GREEN));
         tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_three").withStyle(ChatFormatting.YELLOW));
         int currentFormx = WeaponFormManager.getForm(stack);
         if (currentFormx == 0) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation0").withStyle(ChatFormatting.LIGHT_PURPLE));
         } else if (currentFormx == 1) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation1").withStyle(ChatFormatting.LIGHT_PURPLE));
         }

         if (currentFormx == 0) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip6"));
         } else if (currentFormx == 1) {
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip4"));
         }

         if (Screen.hasShiftDown()) {
            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_one.active.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_two.active.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.scourge_of_the_sands.evo_three.active.tooltip"));
         } else {
            tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
            tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         }

         tooltip.add(Component.literal(""));
      }
   }
}
