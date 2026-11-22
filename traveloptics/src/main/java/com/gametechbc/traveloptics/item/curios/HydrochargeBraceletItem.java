package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.api.compat.Curios;
import com.gametechbc.traveloptics.api.item.curio.AttributeDescriptiveCurio;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class HydrochargeBraceletItem extends AttributeDescriptiveCurio {
   public HydrochargeBraceletItem() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_AQUATIC),
         Curios.BRACELET_SLOT,
         new AttributeContainer(GSLAttributeRegistry.ELEMENTAL_PERMEABILITY, 0.25, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(
         Component.translatable("item.traveloptics.hydrocharge_bracelet.desc1").withStyle(ChatFormatting.GREEN),
         Component.translatable("item.traveloptics.hydrocharge_bracelet.desc").withStyle(ChatFormatting.BLUE)
      );
   }
}
