package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;

public record MaterialSlotSnapshot(int slotIndex, List<MaterialCandidateSnapshot> candidates) {
   public MaterialSlotSnapshot(int slotIndex, List<MaterialCandidateSnapshot> candidates) {
      candidates = List.copyOf(candidates);
      this.slotIndex = slotIndex;
      this.candidates = candidates;
   }
}
