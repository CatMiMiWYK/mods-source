package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

public record MaterialDefinitionSnapshot(
   String ownerKey, MaterialSourceKind sourceKind, List<ResourceLocation> materialSelectors, MaterialTranslationInsight generatedTranslation
) {
   public MaterialDefinitionSnapshot(
      String ownerKey, MaterialSourceKind sourceKind, List<ResourceLocation> materialSelectors, MaterialTranslationInsight generatedTranslation
   ) {
      materialSelectors = List.copyOf(materialSelectors);
      this.ownerKey = ownerKey;
      this.sourceKind = sourceKind;
      this.materialSelectors = materialSelectors;
      this.generatedTranslation = generatedTranslation;
   }
}
