package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;

public record MaterialUsageTreeSnapshot(List<MaterialItemUsageSnapshot> items) {
   public MaterialUsageTreeSnapshot(List<MaterialItemUsageSnapshot> items) {
      items = List.copyOf(items);
      this.items = items;
   }

   public int moduleCount() {
      return this.items.stream().mapToInt(item -> item.modules().size()).sum();
   }

   public int improvementCount() {
      return this.items.stream().flatMap(item -> item.modules().stream()).mapToInt(module -> module.improvements().size()).sum();
   }
}
