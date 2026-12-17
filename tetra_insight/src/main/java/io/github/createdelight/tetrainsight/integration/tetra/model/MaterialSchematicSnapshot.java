package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public record MaterialSchematicSnapshot(
   String schematicKey,
   boolean hasAuthorTranslation,
   int materialOutcomeCount,
   List<ResourceLocation> materialSelectors,
   Set<String> improvementPrefixes,
   Set<String> moduleVariantPrefixes,
   List<MaterialSlotSnapshot> materialSlots,
   MaterialTranslationInsight displayTranslation
) {
   public MaterialSchematicSnapshot(
      String schematicKey,
      boolean hasAuthorTranslation,
      int materialOutcomeCount,
      List<ResourceLocation> materialSelectors,
      Set<String> improvementPrefixes,
      Set<String> moduleVariantPrefixes,
      List<MaterialSlotSnapshot> materialSlots,
      MaterialTranslationInsight displayTranslation
   ) {
      materialSelectors = List.copyOf(materialSelectors);
      improvementPrefixes = Set.copyOf(improvementPrefixes);
      moduleVariantPrefixes = Set.copyOf(moduleVariantPrefixes);
      materialSlots = List.copyOf(materialSlots);
      this.schematicKey = schematicKey;
      this.hasAuthorTranslation = hasAuthorTranslation;
      this.materialOutcomeCount = materialOutcomeCount;
      this.materialSelectors = materialSelectors;
      this.improvementPrefixes = improvementPrefixes;
      this.moduleVariantPrefixes = moduleVariantPrefixes;
      this.materialSlots = materialSlots;
      this.displayTranslation = displayTranslation;
   }

   public MaterialSchematicSnapshot withDisplayTranslation(MaterialTranslationInsight translation) {
      return new MaterialSchematicSnapshot(
         this.schematicKey,
         this.hasAuthorTranslation,
         this.materialOutcomeCount,
         this.materialSelectors,
         this.improvementPrefixes,
         this.moduleVariantPrefixes,
         this.materialSlots,
         translation
      );
   }

   public int candidateCount() {
      return this.materialSlots.stream().mapToInt(slot -> slot.candidates().size()).sum();
   }
}
