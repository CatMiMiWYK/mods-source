package com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.ElementalFuelManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.lament_of_the_moon.LamentOfTheMoonRenderer;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LamentOfTheMoonLevelThreeItem extends LamentOfTheMoonLevelTwoItem implements UniqueItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public LamentOfTheMoonLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getFlameThrowerDamage(LivingEntity living, ItemStack stack) {
      float attackDmg = (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE);
      int form = WeaponFormManager.getManifestation(stack);

      boolean empowered = switch (form) {
         case 0 -> ElementalFuelManager.getAqua(stack) > 0;
         case 1 -> ElementalFuelManager.getNature(stack) > 0;
         case 2 -> ElementalFuelManager.getFire(stack) > 0;
         default -> false;
      };
      float base = attackDmg * (empowered ? 0.25F : this.getUnempoweredFlameThrowerMultiplier());

      float elementSpellPower = switch (form) {
         case 1 -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.FIRE_SPELL_POWER);
         case 2 -> TOGeneralUtils.getSpellPowerScaling(living, TravelopticsAttributes.AQUA_SPELL_POWER);
         default -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.NATURE_SPELL_POWER);
      };
      float genericSpellPower = TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.SPELL_POWER);
      return base * (1.0F + (elementSpellPower - 1.0F) * 1.25F) * (1.0F + (genericSpellPower - 1.0F) * 0.8F);
   }

   @Override
   protected float getBurnDamage(LivingEntity living, int elementType) {
      float base = (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2.0F;

      float elementSpellPower = switch (elementType) {
         case 1 -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.FIRE_SPELL_POWER);
         case 2 -> TOGeneralUtils.getSpellPowerScaling(living, TravelopticsAttributes.AQUA_SPELL_POWER);
         default -> TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.NATURE_SPELL_POWER);
      };
      float genericSpellPower = TOGeneralUtils.getSpellPowerScaling(living, AttributeRegistry.SPELL_POWER);
      return base * (1.0F + (elementSpellPower - 1.0F) * 1.25F) * (1.0F + (genericSpellPower - 1.0F) * 0.8F);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow1"));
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
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_three.active.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_three.tooltip"));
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
