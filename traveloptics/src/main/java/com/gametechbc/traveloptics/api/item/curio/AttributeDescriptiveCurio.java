package com.gametechbc.traveloptics.api.item.curio;

import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class AttributeDescriptiveCurio extends io.redspace.ironsspellbooks.item.curios.CurioBaseItem {
   protected Style descriptionStyle = Style.EMPTY.withColor(ChatFormatting.YELLOW);

   public AttributeDescriptiveCurio(Properties properties, String slotIdentifier, AttributeContainer... attributes) {
      super(properties);
      this.withAttributes(slotIdentifier, attributes);
   }

   public List<Component> getSlotsTooltip(List<Component> tooltips, ItemStack stack) {
      tooltips.addAll(this.getDescriptionLines(stack));
      return super.getSlotsTooltip(tooltips, stack);
   }

   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(this.getDescription(stack));
   }

   public Component getDescription(ItemStack stack) {
      return Component.literal(" ").append(Component.translatable(this.getDescriptionId() + ".desc")).withStyle(this.descriptionStyle);
   }
}
