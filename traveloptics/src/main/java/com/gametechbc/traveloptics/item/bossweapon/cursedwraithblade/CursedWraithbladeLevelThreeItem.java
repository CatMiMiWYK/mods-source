package com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.SoulApexManager;
import com.gametechbc.traveloptics.data_manager.SpiritPointsManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.cursed_wraithblade.CursedWraithbladeItemRenderer;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CursedWraithbladeLevelThreeItem extends CursedWraithbladeLevelTwoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public CursedWraithbladeLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   protected float getSoulConversionRate(Player player) {
      float spellPowerScaling = TOGeneralUtils.getSpellPowerScaling(
         player, AttributeRegistry.SPELL_POWER, AttributeRegistry.ICE_SPELL_POWER
      );
      return 0.75F + spellPowerScaling * 0.25F;
   }

   @Override
   protected float getQuickShotDamage(Player player) {
      float spellPowerScaling = TOGeneralUtils.getSpellPowerScaling(
         player, AttributeRegistry.SPELL_POWER, AttributeRegistry.ICE_SPELL_POWER
      );
      return 15.0F + spellPowerScaling * 5.0F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      int soulApexCount = SoulApexManager.getSoulApexCount(stack);
      boolean hasSoulApex = soulApexCount > 0;
      int currentMode = WeaponFormManager.getForm(stack);
      String modeKey;
      if (hasSoulApex) {
         modeKey = "item.traveloptics.cursed_wraithblade.manifestation.apex_shot";
      } else {
         modeKey = currentMode == 1
            ? "item.traveloptics.cursed_wraithblade.manifestation.quick_shot"
            : "item.traveloptics.cursed_wraithblade.manifestation.total_shot";
      }

      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.soul_collector1"));
      tooltip.add(Component.literal(""));
      tooltip.add(
         Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast")
            .append(Component.literal(" [").withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.translatable(modeKey).withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal("]").withStyle(ChatFormatting.LIGHT_PURPLE))
            .withStyle(ChatFormatting.GREEN)
      );
      if (hasSoulApex) {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast_apex"));
      } else if (currentMode == 1) {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast2"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.tooltip.cursed_blast1"));
      }

      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.cursed_wraithblade.evo_three.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.weapons.manifestation_change.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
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
