package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.traveloptics.api.compat.Curios;
import com.gametechbc.traveloptics.api.item.curio.TalentCurioItem;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EnergyUnboundNecklaceItem extends TalentCurioItem {
   public EnergyUnboundNecklaceItem() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_MECHANIZED),
         Curios.NECKLACE_SLOT,
         new AttributeContainer(AttributeRegistry.LIGHTNING_SPELL_POWER, 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public List<ResourceLocation> getSpellIcons(ItemStack stack) {
      return List.of(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/spell_icons/death_laser.png"));
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(
         Component.translatable("item.traveloptics.energy_unbound_necklace.tooltip.desc1").withStyle(ChatFormatting.GREEN),
         Component.translatable("item.traveloptics.energy_unbound_necklace.tooltip.desc").withStyle(ChatFormatting.BLUE)
      );
   }
}
