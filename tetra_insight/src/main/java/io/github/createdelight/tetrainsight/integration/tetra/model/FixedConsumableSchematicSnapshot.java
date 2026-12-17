package io.github.createdelight.tetrainsight.integration.tetra.model;

import java.util.List;
import java.util.Set;

public record FixedConsumableSchematicSnapshot(String schematicKey, Set<String> aliases, List<FixedConsumableOutcomeSnapshot> outcomes) {
   public FixedConsumableSchematicSnapshot(String schematicKey, Set<String> aliases, List<FixedConsumableOutcomeSnapshot> outcomes) {
      aliases = Set.copyOf(aliases);
      outcomes = List.copyOf(outcomes);
      this.schematicKey = schematicKey;
      this.aliases = aliases;
      this.outcomes = outcomes;
   }

   public boolean matches(String key) {
      return this.schematicKey.equals(key) || this.aliases.contains(key);
   }
}
