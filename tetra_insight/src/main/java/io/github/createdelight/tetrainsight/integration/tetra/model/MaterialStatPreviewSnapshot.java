package io.github.createdelight.tetrainsight.integration.tetra.model;

import net.minecraft.world.item.ItemStack;

public record MaterialStatPreviewSnapshot(ItemStack currentStack, ItemStack previewStack) {
   public MaterialStatPreviewSnapshot(ItemStack currentStack, ItemStack previewStack) {
      currentStack = currentStack.copy();
      previewStack = previewStack.copy();
      this.currentStack = currentStack;
      this.previewStack = previewStack;
   }

   public ItemStack currentStack() {
      return this.currentStack.copy();
   }

   public ItemStack previewStack() {
      return this.previewStack.copy();
   }
}
