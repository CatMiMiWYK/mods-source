package com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.trident_of_the_eternal_maelstrom.EternalMaelstromTridentItemRenderer;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TridentOfTheEternalMaelstromLevelThreeItem extends TridentOfTheEternalMaelstromLevelTwoItem {
   private static ItemDisplayContext transformType;

   public TridentOfTheEternalMaelstromLevelThreeItem(Properties properties) {
      super(properties);
   }

   @Override
   protected float calculateBoltstrikeDamage(Player player) {
      double aquaSpellPower = player.getAttributeValue(TravelopticsAttributes.AQUA_SPELL_POWER);
      float baseDamage = 8.0F * ((Double)WeaponConfig.eternalMaelstromBoltstrikeDamageMultiplier.get()).floatValue();
      return baseDamage * (float)(1.0 + aquaSpellPower * 0.5);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip4"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_three.active.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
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
