package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;

public record MaterialTranslationInsight(String ownerKey, TranslationProvenance provenance, List<MaterialTranslationEntry> entries) {
   public MaterialTranslationInsight(String ownerKey, TranslationProvenance provenance, List<MaterialTranslationEntry> entries) {
      entries = List.copyOf(entries);
      this.ownerKey = ownerKey;
      this.provenance = provenance;
      this.entries = entries;
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }
}
