package com.gametechbc.traveloptics.effects.reversal;

public class ReversalComboManager {
   private static final int MAX_STACKS = 10;
   private static final float STACK_MULTIPLIER = 0.1F;

   public static int incrementStacks(int currentStacks) {
      return Math.min(currentStacks + 1, 10);
   }

   public static float getComboMultiplier(int stacks) {
      return 1.0F + (float)stacks * 0.1F;
   }

   public static float getComboBonus(int stacks) {
      return (float)stacks * 0.1F;
   }

   public static int getMaxStacks() {
      return 10;
   }

   public static float getStackMultiplier() {
      return 0.1F;
   }
}
