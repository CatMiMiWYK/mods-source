package com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.gauntlet_of_extinction.GauntletOfExtinctionItemRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GauntletOfExtinctionLevelThreeItem extends GauntletOfExtinctionLevelTwoItem implements UniqueItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public GauntletOfExtinctionLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   protected int calculateSpiritDamageAmplifier(LivingEntity player) {
      double attackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      return (int)((double)((int)(attackDamage * 0.5)) * (Double)WeaponConfig.gauntletOfExtinctionPrimevalDevourDamageMultiplier.get());
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.tooltip2"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.gauntlet_of_extinction.evo_three.active.tooltip"));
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
      return new GauntletOfExtinctionItemRenderer();
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
