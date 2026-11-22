package com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.data_manager.PlasmaCoreManager;
import com.gametechbc.traveloptics.entity.item.mechanized_wraithblade.MechanizedWraithbladeItemRenderer;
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
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MechanizedWraithbladeLevelThreeItem extends MechanizedWraithbladeItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public MechanizedWraithbladeLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   protected int getPlasmaPointsForSwing(int swingCounter) {
      return switch (swingCounter) {
         case 1 -> 8;
         case 2 -> 15;
         case 3 -> 22;
         default -> 8;
      };
   }

   @Override
   protected double getLaserSpread() {
      return 0.05;
   }

   @Override
   protected float getLaserVelocity() {
      return 1.8F;
   }

   @Override
   protected float calculateFinalLaserDamage(float baseDamage, LivingEntity entity) {
      Holder<Attribute> lightningSpellPower = AttributeRegistry.LIGHTNING_SPELL_POWER;
      double spellPowerMultiplier = entity.getAttributeValue(lightningSpellPower);
      return baseDamage * (float)(0.5 + 0.5 * Math.sqrt(spellPowerMultiplier));
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip2"));
      int plasmaCoreValue = PlasmaCoreManager.getPlasmaCore(stack);
      tooltip.add(Component.literal("⚡ Plasma Core: " + plasmaCoreValue).withStyle(ChatFormatting.GOLD));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.evo_three.active.tooltip"));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_wraithblade.tooltip5"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new MechanizedWraithbladeItemRenderer();
   }
}
