package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public record MaterialItemUsageSnapshot(String itemId, ItemStack itemStack, String name, List<MaterialModuleUsageSnapshot> modules) {
   public MaterialItemUsageSnapshot(String itemId, ItemStack itemStack, String name, List<MaterialModuleUsageSnapshot> modules) {
      itemStack = itemStack.copy();
      modules = List.copyOf(modules);
      this.itemId = itemId;
      this.itemStack = itemStack;
      this.name = name;
      this.modules = modules;
   }

   public ItemStack itemStack() {
      return this.itemStack.copy();
   }
}
