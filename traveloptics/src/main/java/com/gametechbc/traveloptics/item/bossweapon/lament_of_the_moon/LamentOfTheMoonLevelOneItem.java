package com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.ElementalFuelManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.lament_of_the_moon.LamentOfTheMoonRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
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
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LamentOfTheMoonLevelOneItem extends LamentOfTheMoonItem implements UniqueItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public LamentOfTheMoonLevelOneItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getUnempoweredFlameThrowerMultiplier() {
      return 0.06F;
   }

   @Override
   protected float getElementalFuelMultiplier() {
      return 0.75F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest1_evo"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow1_evo"));
      tooltip.add(Component.literal(""));
      tooltip.add(
         Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.stance")
            .withStyle(ChatFormatting.GREEN)
            .append(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.stance1"))
      );
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_one.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      int form = WeaponFormManager.getManifestation(stack);

      Component name = switch (form) {
         case 1 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation1").withStyle(s -> s.withColor(16746269));
         case 2 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation2").withStyle(s -> s.withColor(7787510));
         default -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation0").withStyle(s -> s.withColor(7591680));
      };
      Component manifestationLabel = Component.translatable("item.traveloptics.weapons.manifestation_label").withStyle(s -> s.withColor(16770650));
      tooltip.add(manifestationLabel.copy().append(name));
      Component fuelLabel = Component.literal("Elemental Fuel: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalFuelManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalFuelManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalFuelManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalFuelManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      tooltip.add(fuelLabel.copy().append(nature).append(fire).append(aqua).append(luna));
      tooltip.add(Component.literal(""));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new LamentOfTheMoonRenderer();
   }
}
