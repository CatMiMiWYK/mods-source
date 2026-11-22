package com.gametechbc.traveloptics.item.staff;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.GeoStaffItem;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.item.staff_of_the_storm_empress.StaffOfTheStormEmpressRenderer;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.StaffTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class StaffOfTheStormEmpressItem extends GeoStaffItem implements IPresetSpellContainer {
   public static ItemDisplayContext transformType;
   private static final java.util.function.Supplier<StaffTier> STORM_EMPRESS_TIER = () -> new StaffTier(
      9.0F * ((Double)SpellsConfig.stormEmpressStaffDamageMultiplier.get()).floatValue(),
      -3.0F * ((Double)SpellsConfig.stormEmpressStaffAttackSpeedMultiplier.get()).floatValue(),
      new AttributeContainer[]{
         new AttributeContainer(
            TravelopticsAttributes.AQUA_SPELL_POWER, 0.2 * (Double)SpellsConfig.stormEmpressStaffAquaSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(
            AttributeRegistry.LIGHTNING_SPELL_POWER, 0.2 * (Double)SpellsConfig.stormEmpressStaffLightningSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(AttributeRegistry.MANA_REGEN, 0.2 * (Double)SpellsConfig.stormEmpressStaffManaRegenMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
      }
   );

   public StaffOfTheStormEmpressItem() {
      super(ItemPropertiesHelper.equipment().stacksTo(1).rarity(TravelopticsItems.RARITY_AQUATIC), STORM_EMPRESS_TIER);
   }

   public void initializeSpellContainer(ItemStack itemStack) {
      if (itemStack != null) {
         if (!ISpellContainer.isSpellContainer(itemStack)) {
            ISpellContainer spellContainer = ISpellContainer.create(1, true, false);
            io.redspace.ironsspellbooks.api.spells.ISpellContainer.set(itemStack, spellContainer);
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.staff_of_the_storm_empress.tooltip").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.translatable("item.traveloptics.staff_of_the_storm_empress.tooltip1").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new StaffOfTheStormEmpressRenderer();
   }
}
