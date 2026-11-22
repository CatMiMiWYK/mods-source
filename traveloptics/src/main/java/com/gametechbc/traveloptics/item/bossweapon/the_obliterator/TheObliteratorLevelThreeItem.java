package com.gametechbc.traveloptics.item.bossweapon.the_obliterator;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.the_obliterator.evo_three.TheObliteratorLevelThreeRenderer;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TheObliteratorLevelThreeItem extends TheObliteratorLevelTwoItem {
   public TheObliteratorLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getPortalDamage(LivingEntity caster) {
      double enderSpellPower = caster.getAttributeValue(AttributeRegistry.ENDER_SPELL_POWER);
      float baseDamage = 15.0F;
      float scaledDamage = (float)((double)baseDamage + (double)baseDamage * 0.35 * Math.sqrt(enderSpellPower - 1.0));
      return (float)((double)scaledDamage * (Double)WeaponConfig.theObliteratorOblivionRayDamageMultiplier.get());
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip0"));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip3"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_three.active.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new TheObliteratorLevelThreeRenderer();
   }
}
