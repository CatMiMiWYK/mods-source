package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;

public record MaterialModuleUsageSnapshot(
   String slotName,
   String name,
   MaterialUsageGlyphSnapshot glyph,
   MaterialUsageNavigationSnapshot navigation,
   MaterialStatPreviewSnapshot statPreview,
   boolean usesMaterialDirectly,
   List<MaterialImprovementUsageSnapshot> improvements
) {
   public MaterialModuleUsageSnapshot(
      String slotName,
      String name,
      MaterialUsageGlyphSnapshot glyph,
      MaterialUsageNavigationSnapshot navigation,
      MaterialStatPreviewSnapshot statPreview,
      boolean usesMaterialDirectly,
      List<MaterialImprovementUsageSnapshot> improvements
   ) {
      improvements = List.copyOf(improvements);
      this.slotName = slotName;
      this.name = name;
      this.glyph = glyph;
      this.navigation = navigation;
      this.statPreview = statPreview;
      this.usesMaterialDirectly = usesMaterialDirectly;
      this.improvements = improvements;
   }
}
