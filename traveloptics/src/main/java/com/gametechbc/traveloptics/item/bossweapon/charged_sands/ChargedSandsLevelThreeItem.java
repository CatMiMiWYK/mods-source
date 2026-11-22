package com.gametechbc.traveloptics.item.bossweapon.charged_sands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.charged_sands.ChargedSandsItemRenderer;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ChargedSandsLevelThreeItem extends ChargedSandsLevelTwoItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ChargedSandsLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getProjectileDamage(LivingEntity owner) {
      float baseDamage = 6.0F;
      float spellPowerMultiplier = TOGeneralUtils.getSpellPowerScaling(
         owner, AttributeRegistry.SPELL_POWER, AttributeRegistry.LIGHTNING_SPELL_POWER
      );
      return baseDamage * spellPowerMultiplier * ((Double)WeaponConfig.chargedSandsArcStormDamageMultiplier.get()).floatValue();
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip3"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_three.active.tooltip"));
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
      return new ChargedSandsItemRenderer();
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
