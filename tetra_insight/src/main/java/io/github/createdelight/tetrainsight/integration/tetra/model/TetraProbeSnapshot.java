package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import java.util.stream.Stream;

public record TetraProbeSnapshot(
   List<MaterialDefinitionSnapshot> materialImprovements, List<MaterialDefinitionSnapshot> materialVariants, List<MaterialSchematicSnapshot> materialSchematics
) {
   public static final TetraProbeSnapshot EMPTY = new TetraProbeSnapshot(List.of(), List.of(), List.of());

   public TetraProbeSnapshot(
      List<MaterialDefinitionSnapshot> materialImprovements,
      List<MaterialDefinitionSnapshot> materialVariants,
      List<MaterialSchematicSnapshot> materialSchematics
   ) {
      materialImprovements = List.copyOf(materialImprovements);
      materialVariants = List.copyOf(materialVariants);
      materialSchematics = List.copyOf(materialSchematics);
      this.materialImprovements = materialImprovements;
      this.materialVariants = materialVariants;
      this.materialSchematics = materialSchematics;
   }

   public long missingTranslationCount() {
      return this.materialSchematics.stream().filter(schematic -> !schematic.hasAuthorTranslation()).count();
   }

   public List<MaterialDefinitionSnapshot> linkedDefinitions(MaterialSchematicSnapshot schematic) {
      return Stream.concat(this.materialImprovements.stream(), this.materialVariants.stream()).filter(definition -> {
         return switch (definition.sourceKind()) {
            case IMPROVEMENT -> schematic.improvementPrefixes().contains(definition.ownerKey());
            case MODULE_VARIANT -> schematic.moduleVariantPrefixes().contains(definition.ownerKey());
         };
      }).toList();
   }

   public long linkedMaterialSchematicCount() {
      return this.materialSchematics.stream().filter(schematic -> !this.linkedDefinitions(schematic).isEmpty()).count();
   }

   public long missingTranslationWithLinkedDefinitionCount() {
      return this.materialSchematics
         .stream()
         .filter(schematic -> !schematic.hasAuthorTranslation())
         .filter(schematic -> !this.linkedDefinitions(schematic).isEmpty())
         .count();
   }

   public int totalMaterialCandidateCount() {
      return this.materialSchematics.stream().mapToInt(MaterialSchematicSnapshot::candidateCount).sum();
   }

   public long globalHiddenMaterialCandidateCount() {
      return this.materialSchematics
         .stream()
         .flatMap(schematic -> schematic.materialSlots().stream())
         .flatMap(slot -> slot.candidates().stream())
         .filter(MaterialCandidateSnapshot::hiddenInGlobalMaterialBrowser)
         .count();
   }

   public long displayTranslationCount(TranslationProvenance provenance) {
      return this.materialSchematics.stream().filter(schematic -> schematic.displayTranslation().provenance() == provenance).count();
   }

   public boolean isEmpty() {
      return this.materialImprovements.isEmpty() && this.materialVariants.isEmpty() && this.materialSchematics.isEmpty();
   }
}
