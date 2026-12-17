package io.github.createdelight.tetrainsight.integration.tetra.model;

import net.minecraft.world.item.ItemStack;

public record MaterialUsageNavigationSnapshot(ItemStack itemStack, String slot, String schematicKey, String parentSchematicKey) {
   public MaterialUsageNavigationSnapshot(ItemStack itemStack, String slot, String schematicKey, String parentSchematicKey) {
      itemStack = itemStack.copy();
      this.itemStack = itemStack;
      this.slot = slot;
      this.schematicKey = schematicKey;
      this.parentSchematicKey = parentSchematicKey;
   }

   public ItemStack itemStack() {
      return this.itemStack.copy();
   }

   public static MaterialUsageNavigationSnapshot schematic(ItemStack itemStack, String slot, String schematicKey) {
      return new MaterialUsageNavigationSnapshot(itemStack, slot, schematicKey, "");
   }

   public static MaterialUsageNavigationSnapshot improvement(ItemStack parentStack, String slot, String schematicKey, String parentSchematicKey) {
      return new MaterialUsageNavigationSnapshot(parentStack, slot, schematicKey, parentSchematicKey);
   }

   public boolean opensImprovementPage() {
      return this.parentSchematicKey != null && !this.parentSchematicKey.isBlank();
   }
}
