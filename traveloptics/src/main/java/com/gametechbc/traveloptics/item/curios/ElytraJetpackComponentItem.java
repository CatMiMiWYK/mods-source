package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.traveloptics.api.compat.Curios;
import com.gametechbc.traveloptics.api.item.curio.AttributeDescriptiveCurio;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class ElytraJetpackComponentItem extends AttributeDescriptiveCurio {
   public ElytraJetpackComponentItem() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_MECHANIZED),
         Curios.BELT_SLOT,
         new AttributeContainer(AttributeRegistry.CASTING_MOVESPEED, 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(
         Component.translatable("item.traveloptics.elytra_jetpack_component.tooltip1").withStyle(ChatFormatting.GREEN),
         Component.translatable("item.traveloptics.elytra_jetpack_component.tooltip").withStyle(ChatFormatting.BLUE)
      );
   }
}
