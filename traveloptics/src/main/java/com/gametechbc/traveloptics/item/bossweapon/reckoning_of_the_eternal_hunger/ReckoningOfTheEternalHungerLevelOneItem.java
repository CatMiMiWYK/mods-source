package com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.ElementalAspectsManager;
import com.gametechbc.traveloptics.entity.item.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ReckoningOfTheEternalHungerLevelOneItem extends ReckoningOfTheEternalHungerItem implements UniqueItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ReckoningOfTheEternalHungerLevelOneItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected void onHeavyAttackHit(ItemStack stack, LivingEntity living) {
      ElementalAspectsManager.addRandomAspect(stack, living.getRandom().nextFloat() < 0.5F ? 5 : 3);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.severance1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.tooltip.grind1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_one.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      Component label = Component.literal("Elemental Aspects: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalAspectsManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalAspectsManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalAspectsManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalAspectsManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      tooltip.add(label.copy().append(nature).append(fire).append(aqua).append(luna));
      tooltip.add(Component.literal(""));
   }

   @Override
   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ReckoningOfTheEternalHungerRenderer();
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
