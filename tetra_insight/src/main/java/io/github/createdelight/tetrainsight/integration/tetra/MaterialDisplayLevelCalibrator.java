package io.github.createdelight.tetrainsight.integration.tetra;

import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialDefinitionSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialInputChannel;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialOutputKind;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialSchematicSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialTranslationEntry;
import io.github.createdelight.tetrainsight.integration.tetra.model.TetraProbeSnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MaterialDisplayLevelCalibrator {
   private final Map<MaterialDisplayLevelCalibrator.EntryKey, Double> exactUnits;
   private final Map<MaterialDisplayLevelCalibrator.FamilyKey, Double> familyUnits;
   private final Map<MaterialOutputKind, Double> kindUnits;
   private final int maximumDisplayLevel;

   private MaterialDisplayLevelCalibrator(
      Map<MaterialDisplayLevelCalibrator.EntryKey, Double> exactUnits,
      Map<MaterialDisplayLevelCalibrator.FamilyKey, Double> familyUnits,
      Map<MaterialOutputKind, Double> kindUnits,
      int maximumDisplayLevel
   ) {
      this.exactUnits = Map.copyOf(exactUnits);
      this.familyUnits = Map.copyOf(familyUnits);
      this.kindUnits = Map.copyOf(kindUnits);
      this.maximumDisplayLevel = maximumDisplayLevel;
   }

   public static MaterialDisplayLevelCalibrator from(TetraProbeSnapshot snapshot) {
      Map<MaterialDisplayLevelCalibrator.EntryKey, List<Double>> exactSamples = new HashMap<>();
      Map<MaterialDisplayLevelCalibrator.FamilyKey, List<Double>> familySamples = new HashMap<>();
      Map<MaterialOutputKind, List<Double>> kindSamples = new HashMap<>();
      int maximumLevel = 1;

      for (MaterialSchematicSnapshot schematic : snapshot.materialSchematics()) {
         if (schematic.hasAuthorTranslation()) {
            List<MaterialTranslationEntry> actualEntries = snapshot.linkedDefinitions(schematic)
               .stream()
               .map(MaterialDefinitionSnapshot::generatedTranslation)
               .flatMap(translation -> translation.entries().stream())
               .toList();

            for (MaterialTranslationEntry authorEntry : schematic.displayTranslation().entries()) {
               maximumLevel = Math.max(maximumLevel, Math.abs(authorEntry.generatedDisplayLevel()));
               actualEntries.stream()
                  .filter(actual -> MaterialTranslationResolver.sameOutput(authorEntry, actual))
                  .filter(actual -> Math.signum(actual.actualCoefficient()) == (double)Math.signum((float)authorEntry.generatedDisplayLevel()))
                  .max(Comparator.comparingDouble(actual -> Math.abs(actual.actualCoefficient())))
                  .ifPresent(actual -> {
                     double unit = Math.abs(actual.actualCoefficient()) / (double)Math.abs(authorEntry.generatedDisplayLevel());
                     if (Double.isFinite(unit) && unit > 0.0) {
                        exactSamples.computeIfAbsent(MaterialDisplayLevelCalibrator.EntryKey.from(actual), ignored -> new ArrayList<>()).add(unit);
                        familySamples.computeIfAbsent(MaterialDisplayLevelCalibrator.FamilyKey.from(actual), ignored -> new ArrayList<>()).add(unit);
                        kindSamples.computeIfAbsent(actual.outputKind(), ignored -> new ArrayList<>()).add(unit);
                     }
                  });
            }
         }
      }

      return new MaterialDisplayLevelCalibrator(medians(exactSamples), medians(familySamples), medians(kindSamples), maximumLevel);
   }

   public int displayLevel(MaterialTranslationEntry entry) {
      double coefficient = entry.actualCoefficient();
      if (Double.isFinite(coefficient) && coefficient != 0.0) {
         double unit = this.exactUnits
            .getOrDefault(
               MaterialDisplayLevelCalibrator.EntryKey.from(entry),
               this.familyUnits
                  .getOrDefault(MaterialDisplayLevelCalibrator.FamilyKey.from(entry), this.kindUnits.getOrDefault(entry.outputKind(), Math.abs(coefficient)))
            );
         int magnitude = (int)Math.round(Math.abs(coefficient) / unit);
         magnitude = Math.max(1, Math.min(this.maximumDisplayLevel, magnitude));
         return coefficient > 0.0 ? magnitude : -magnitude;
      } else {
         return 0;
      }
   }

   private static <K> Map<K, Double> medians(Map<K, List<Double>> samples) {
      Map<K, Double> result = new HashMap<>();
      samples.forEach((key, values) -> {
         List<Double> sorted = values.stream().sorted().toList();
         int middle = sorted.size() / 2;
         double median = sorted.size() % 2 == 0 ? (sorted.get(middle - 1) + sorted.get(middle)) / 2.0 : sorted.get(middle);
         result.put((K)key, median);
      });
      return result;
   }

   private static record EntryKey(MaterialInputChannel input, MaterialOutputKind outputKind, String outputId, String operation) {
      private static MaterialDisplayLevelCalibrator.EntryKey from(MaterialTranslationEntry entry) {
         return new MaterialDisplayLevelCalibrator.EntryKey(entry.input(), entry.outputKind(), entry.outputId(), entry.operation());
      }
   }

   private static record FamilyKey(MaterialInputChannel input, MaterialOutputKind outputKind, String operation) {
      private static MaterialDisplayLevelCalibrator.FamilyKey from(MaterialTranslationEntry entry) {
         return new MaterialDisplayLevelCalibrator.FamilyKey(entry.input(), entry.outputKind(), entry.operation());
      }
   }
}
