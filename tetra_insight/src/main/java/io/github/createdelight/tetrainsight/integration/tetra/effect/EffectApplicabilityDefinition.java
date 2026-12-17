package io.github.createdelight.tetrainsight.integration.tetra.effect;

import io.github.createdelight.tetrainsight.integration.tetra.model.EffectScope;
import io.github.createdelight.tetrainsight.integration.tetra.model.EffectTrigger;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public record EffectApplicabilityDefinition(List<EffectScope> scopes, List<EffectTrigger> triggers, String stackingTranslationKey, String evidenceTranslationKey) {
   public EffectApplicabilityDefinition(List<EffectScope> scopes, List<EffectTrigger> triggers, String stackingTranslationKey, String evidenceTranslationKey) {
      scopes = List.copyOf(scopes);
      triggers = List.copyOf(triggers);
      this.scopes = scopes;
      this.triggers = triggers;
      this.stackingTranslationKey = stackingTranslationKey;
      this.evidenceTranslationKey = evidenceTranslationKey;
   }

   @SafeVarargs
   public static List<EffectApplicabilityDefinition> merge(List<EffectApplicabilityDefinition>... sources) {
      return Stream.of(sources).flatMap(Collection::stream).distinct().toList();
   }
}
