package io.github.createdelight.tetrainsight.client;

import java.util.IdentityHashMap;
import java.util.Map;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

public final class ImprovementPreviewContext {
   private static final Map<OutcomePreview, UpgradeSchematic> SCHEMATICS = new IdentityHashMap<>();

   private ImprovementPreviewContext() {
   }

   public static void clear() {
      SCHEMATICS.clear();
   }

   public static void register(UpgradeSchematic schematic, OutcomePreview[] previews) {
      for (OutcomePreview preview : previews) {
         SCHEMATICS.put(preview, schematic);
      }
   }

   public static UpgradeSchematic find(OutcomePreview preview) {
      return SCHEMATICS.get(preview);
   }
}
