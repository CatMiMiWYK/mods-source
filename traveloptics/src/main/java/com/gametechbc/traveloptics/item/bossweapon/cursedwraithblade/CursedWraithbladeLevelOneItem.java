package com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.SoulApexManager;
import com.gametechbc.traveloptics.data_manager.SpiritPointsManager;
import com.gametechbc.traveloptics.entity.item.cursed_wraithblade.CursedWraithbladeItemRenderer;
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
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CursedWraithbladeLevelOneItem extends CursedWraithbladeItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public CursedWraithbladeLevelOneItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   protected int calculateSpiritPointsGain(int swingCounter) {
      return (int)((float)super.calculateSpiritPointsGain(swingCounter) * 1.5F);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      boolean hasSoulApex = soulApexCount > 0;
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector1"));
      tooltip.add(Component.literal(""));
      if (hasSoulApex) {
         tooltip.add(
            Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast")
               .append(Component.literal(" [").withStyle(ChatFormatting.LIGHT_PURPLE))
               .append(Component.translatable("item.traveloptics.cursed_wraithblade.manifestation.apex_shot").withStyle(ChatFormatting.LIGHT_PURPLE))
               .append(Component.literal("]").withStyle(ChatFormatting.LIGHT_PURPLE))
               .withStyle(ChatFormatting.GREEN)
         );
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast_apex"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast1"));
      }

      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_one.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      int spiritPoints = SpiritPointsManager.getSpiritPoints(stack);
      int maxSoulApex = 5;
      int maxSpiritPoints = 200;
      tooltip.add(
         Component.translatable(
               "item.traveloptics.cursed_wraithblade.tooltip.soul_resources", new Object[]{soulApexCount, maxSoulApex, spiritPoints, maxSpiritPoints}
            )
            .withStyle(ChatFormatting.GOLD)
      );
      tooltip.add(Component.literal(""));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new CursedWraithbladeItemRenderer();
   }
}
