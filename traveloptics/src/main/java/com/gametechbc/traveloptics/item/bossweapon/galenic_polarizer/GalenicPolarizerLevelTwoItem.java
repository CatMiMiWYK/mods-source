package com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.GalenaChargeManager;
import com.gametechbc.traveloptics.entity.item.galenic_polarizer.GalenicPolarizerRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class GalenicPolarizerLevelTwoItem extends GalenicPolarizerLevelOneItem {
   public GalenicPolarizerLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected boolean shouldGrantBonusCharge(LivingEntity attacker) {
      return attacker.level().random.nextFloat() < 0.5F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip1"));
      tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.tooltip2"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
      }

      int scarletCharge = GalenaChargeManager.getScarletCharge(stack);
      int azureCharge = GalenaChargeManager.getAzureCharge(stack);
      tooltip.add(
         Component.literal("⚡ Galena Power: ")
            .withStyle(ChatFormatting.GOLD)
            .append(Component.literal("Scarlet " + scarletCharge).withStyle(style -> style.withColor(16711722)))
            .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal("Azure " + azureCharge).withStyle(style -> style.withColor(24815)))
      );
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.galenic_polarizer.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new GalenicPolarizerRenderer();
   }
}
