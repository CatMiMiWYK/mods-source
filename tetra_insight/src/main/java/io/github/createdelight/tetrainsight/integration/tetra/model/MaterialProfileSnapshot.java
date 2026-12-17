package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;

public record MaterialProfileSnapshot(
   String materialKey,
   String category,
   Float primary,
   Float secondary,
   Float tertiary,
   float durability,
   float integrityGain,
   float integrityCost,
   int magicCapacity,
   int toolLevel,
   float toolEfficiency,
   int glyphTint,
   boolean hiddenInGlobalMaterialBrowser,
   List<MaterialItemSource> sourceItems,
   int attributeCount,
   int effectCount,
   int aspectCount,
   int featureCount,
   int improvementCount
) {
   public MaterialProfileSnapshot(
      String materialKey,
      String category,
      Float primary,
      Float secondary,
      Float tertiary,
      float durability,
      float integrityGain,
      float integrityCost,
      int magicCapacity,
      int toolLevel,
      float toolEfficiency,
      int glyphTint,
      boolean hiddenInGlobalMaterialBrowser,
      List<MaterialItemSource> sourceItems,
      int attributeCount,
      int effectCount,
      int aspectCount,
      int featureCount,
      int improvementCount
   ) {
      sourceItems = List.copyOf(sourceItems);
      this.materialKey = materialKey;
      this.category = category;
      this.primary = primary;
      this.secondary = secondary;
      this.tertiary = tertiary;
      this.durability = durability;
      this.integrityGain = integrityGain;
      this.integrityCost = integrityCost;
      this.magicCapacity = magicCapacity;
      this.toolLevel = toolLevel;
      this.toolEfficiency = toolEfficiency;
      this.glyphTint = glyphTint;
      this.hiddenInGlobalMaterialBrowser = hiddenInGlobalMaterialBrowser;
      this.sourceItems = sourceItems;
      this.attributeCount = attributeCount;
      this.effectCount = effectCount;
      this.aspectCount = aspectCount;
      this.featureCount = featureCount;
      this.improvementCount = improvementCount;
   }
}
