package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record FixedConsumableOutcomeSnapshot(List<ItemStack> materials, ResourceLocation materialTag, int count) {
   public FixedConsumableOutcomeSnapshot(List<ItemStack> materials, ResourceLocation materialTag, int count) {
      materials = materials.stream().<ItemStack>map(ItemStack::copy).toList();
      this.materials = materials;
      this.materialTag = materialTag;
      this.count = count;
   }
}
