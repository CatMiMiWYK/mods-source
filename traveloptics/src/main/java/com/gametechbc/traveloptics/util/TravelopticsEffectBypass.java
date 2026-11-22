package com.gametechbc.traveloptics.util;

public class TravelopticsEffectBypass {
   private static boolean bypassActive = false;

   public static void runWithBypass(Runnable action) {
      bypassActive = true;

      try {
         action.run();
      } finally {
         bypassActive = false;
      }
   }

   public static boolean isBypassActive() {
      return bypassActive;
   }
}
