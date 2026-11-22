package com.gametechbc.traveloptics.api.item.curio;

import com.gametechbc.traveloptics.api.tooltip.TalentCurioTooltip;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TalentCurioItem extends AttributeDescriptiveCurio {
   public TalentCurioItem(Properties properties, String slotIdentifier, AttributeContainer... attributes) {
      super(properties, slotIdentifier, attributes);
   }

   @OnlyIn(Dist.CLIENT)
   public List<ResourceLocation> getSpellIcons(ItemStack stack) {
      return List.of();
   }

   @OnlyIn(Dist.CLIENT)
   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      List<ResourceLocation> icons = this.getSpellIcons(stack);
      return icons.isEmpty() ? Optional.empty() : Optional.of(new TalentCurioTooltip(icons));
   }
}
