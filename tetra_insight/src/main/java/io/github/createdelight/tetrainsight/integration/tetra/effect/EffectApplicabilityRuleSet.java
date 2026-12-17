package io.github.createdelight.tetrainsight.integration.tetra.effect;

import java.util.List;

public record EffectApplicabilityRuleSet(boolean replace, List<EffectApplicabilityDefinition> definitions) {
   public EffectApplicabilityRuleSet(boolean replace, List<EffectApplicabilityDefinition> definitions) {
      definitions = List.copyOf(definitions);
      this.replace = replace;
      this.definitions = definitions;
   }
}
