package com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch;

import net.minecraft.core.Holder;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.flames_of_eldritch.evo_three.FlamesOfEldritchLevelThreeRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class FlamesOfEldritchLevelThreeItem extends FlamesOfEldritchLevelTwoItem {
   public FlamesOfEldritchLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected int getMaxStacks() {
      return 3;
   }

   @Override
   protected void applyBlazingBrand(ItemStack stack, LivingEntity target, LivingEntity attacker, Holder<MobEffect> effect) {
      MobEffectInstance currentEffect = target.getEffect(effect);
      int currentAmplifier = currentEffect != null ? currentEffect.getAmplifier() : -1;
      if (currentAmplifier >= 0) {
         int newAmplifier = Math.min(currentAmplifier + 1, this.getMaxStacks() - 1);
         target.addEffect(new MobEffectInstance(effect, this.getEffectDuration(), newAmplifier));
      } else {
         target.addEffect(new MobEffectInstance(effect, this.getEffectDuration(), 0));
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_three").withStyle(ChatFormatting.YELLOW));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip4"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_three.active.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new FlamesOfEldritchLevelThreeRenderer();
   }
}
