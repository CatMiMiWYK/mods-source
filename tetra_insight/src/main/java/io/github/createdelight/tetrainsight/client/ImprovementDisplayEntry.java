package io.github.createdelight.tetrainsight.client;

import java.util.Arrays;
import java.util.List;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

public record ImprovementDisplayEntry(UpgradeSchematic schematic, String improvementKey, List<ImprovementChainEntry> chain, OutcomePreview[] previews) {
   public ImprovementDisplayEntry(UpgradeSchematic schematic, String improvementKey, List<ImprovementChainEntry> chain, OutcomePreview[] previews) {
      chain = List.copyOf(chain);
      previews = Arrays.copyOf(previews, previews.length);
      this.schematic = schematic;
      this.improvementKey = improvementKey;
      this.chain = chain;
      this.previews = previews;
   }

   public static ImprovementDisplayEntry single(UpgradeSchematic schematic, OutcomePreview[] previews) {
      return new ImprovementDisplayEntry(schematic, "", List.of(), previews);
   }

   public static ImprovementDisplayEntry chain(String improvementKey, List<ImprovementChainEntry> entries) {
      return new ImprovementDisplayEntry(
         entries.get(0).schematic(), improvementKey, entries, entries.stream().map(ImprovementChainEntry::preview).toArray(OutcomePreview[]::new)
      );
   }

   public boolean isChain() {
      return !this.chain.isEmpty();
   }

   public OutcomePreview[] previews() {
      return Arrays.copyOf(this.previews, this.previews.length);
   }
}
