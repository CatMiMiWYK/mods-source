package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public record MaterialCandidateSnapshot(
   String materialKey,
   String category,
   int slotIndex,
   int requiredQuantity,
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
   List<MaterialAttributeSnapshot> attributes,
   List<MaterialEffectSnapshot> effects,
   List<MaterialToolSnapshot> requiredTools,
   List<String> features,
   Map<String, Integer> improvements,
   List<ResourceLocation> matchedSelectors
) {
   public MaterialCandidateSnapshot(
      String materialKey,
      String category,
      int slotIndex,
      int requiredQuantity,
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
      List<MaterialAttributeSnapshot> attributes,
      List<MaterialEffectSnapshot> effects,
      List<MaterialToolSnapshot> requiredTools,
      List<String> features,
      Map<String, Integer> improvements,
      List<ResourceLocation> matchedSelectors
   ) {
      sourceItems = List.copyOf(sourceItems);
      attributes = List.copyOf(attributes);
      effects = List.copyOf(effects);
      requiredTools = List.copyOf(requiredTools);
      features = List.copyOf(features);
      improvements = Map.copyOf(improvements);
      matchedSelectors = List.copyOf(matchedSelectors);
      this.materialKey = materialKey;
      this.category = category;
      this.slotIndex = slotIndex;
      this.requiredQuantity = requiredQuantity;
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
      this.attributes = attributes;
      this.effects = effects;
      this.requiredTools = requiredTools;
      this.features = features;
      this.improvements = improvements;
      this.matchedSelectors = matchedSelectors;
   }
}
