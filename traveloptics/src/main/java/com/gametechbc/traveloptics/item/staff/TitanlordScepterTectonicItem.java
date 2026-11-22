package com.gametechbc.traveloptics.item.staff;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.GeoStaffItem;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.item.titanlord_scepter.tectonic.TitanlordScepterTectonicRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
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

public class TitanlordScepterTectonicItem extends GeoStaffItem {
   public static ItemDisplayContext transformType;
   private static final java.util.function.Supplier<StaffTier> TITANLORD_TECTONIC_TIER = () -> new StaffTier(
      9.0F * ((Double)SpellsConfig.titanlordScepterDamageMultiplier.get()).floatValue(),
      -3.0F * ((Double)SpellsConfig.titanlordScepterAttackSpeedMultiplier.get()).floatValue(),
      new AttributeContainer[]{
         new AttributeContainer(
            AttributeRegistry.FIRE_SPELL_POWER, 0.3 * (Double)SpellsConfig.titanlordScepterSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(
            AttributeRegistry.COOLDOWN_REDUCTION, 0.1 * (Double)SpellsConfig.titanlordScepterCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
         ),
         new AttributeContainer(AttributeRegistry.MANA_REGEN, 0.1 * (Double)SpellsConfig.titanlordScepterManaRegenMultiplier.get(), Operation.ADD_MULTIPLIED_BASE)
      }
   );

   public TitanlordScepterTectonicItem() {
      super(ItemPropertiesHelper.equipment().stacksTo(1).rarity(TravelopticsItems.RARITY_TECTONIC), TITANLORD_TECTONIC_TIER);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      if ((Boolean)SpellsConfig.titanlordScepterGrantRecast.get()) {
         tooltip.add(Component.translatable("item.traveloptics.titanlord_scepter.desc").withStyle(ChatFormatting.YELLOW));
      }

      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new TitanlordScepterTectonicRenderer();
   }
}
