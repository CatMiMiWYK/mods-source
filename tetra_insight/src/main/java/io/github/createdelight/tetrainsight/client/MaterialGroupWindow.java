package io.github.createdelight.tetrainsight.client;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public record MaterialGroupWindow(List<Integer> visibleIndices, int hiddenCount) {
   public static final int COLLAPSE_THRESHOLD = 8;
   public static final int COMPACT_MATERIAL_COUNT = 7;

   public MaterialGroupWindow(List<Integer> visibleIndices, int hiddenCount) {
      visibleIndices = List.copyOf(visibleIndices);
      this.visibleIndices = visibleIndices;
      this.hiddenCount = hiddenCount;
   }

   public static MaterialGroupWindow of(int totalCount, int selectedIndex, boolean expanded) {
      return of(totalCount, selectedIndex, expanded, 7);
   }

   public static MaterialGroupWindow of(int totalCount, int selectedIndex, boolean expanded, int compactCount) {
      int safeTotal = Math.max(0, totalCount);
      int safeCompactCount = Math.max(1, compactCount);
      int collapseThreshold = Math.max(8, safeCompactCount);
      if (!expanded && safeTotal > collapseThreshold) {
         List<Integer> visible = new ArrayList<>(safeCompactCount);
         int leadingCount = selectedIndex >= safeCompactCount && selectedIndex < safeTotal ? safeCompactCount - 1 : safeCompactCount;

         for (int index = 0; index < leadingCount; index++) {
            visible.add(index);
         }

         if (leadingCount < safeCompactCount) {
            visible.add(selectedIndex);
         }

         return new MaterialGroupWindow(visible, safeTotal - visible.size());
      } else {
         return new MaterialGroupWindow(IntStream.range(0, safeTotal).boxed().toList(), 0);
      }
   }
}
