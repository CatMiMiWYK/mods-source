package com.gametechbc.traveloptics.api.tooltip;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record TalentCurioTooltip(List<ResourceLocation> icons) implements TooltipComponent {
}
