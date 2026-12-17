package io.github.createdelight.tetrainsight.integration.tetra;

import java.util.function.Predicate;

public final class PreviewPredicate {
   private PreviewPredicate() {
   }

   public static <T> Predicate<T> rejectingNulls(Predicate<T> delegate) {
      return value -> value != null && delegate.test(value);
   }
}
