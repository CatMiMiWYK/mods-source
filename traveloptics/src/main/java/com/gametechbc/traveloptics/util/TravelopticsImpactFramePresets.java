package com.gametechbc.traveloptics.util;

import com.gametechbc.traveloptics.network.ImpactFramePacket;
import java.util.List;

public class TravelopticsImpactFramePresets {
   public static final int[] NATURE_SHADOWS = new int[]{67072, 202506, 668678};
   public static final int[] NATURE_TONES = new int[]{404483, 404483, 938504, 1407244, 1031680, 7591680, 9240328};
   public static final int[] FIRE_SHADOWS = new int[]{655872, 1967617, 4000257};
   public static final int[] FIRE_TONES = new int[]{1967617, 4000257, 8261378, 10955266, 14042880, 16746269, 16758332};
   public static final int[] AQUA_SHADOWS = new int[]{67599, 267295, 470082};
   public static final int[] AQUA_TONES = new int[]{335923, 335923, 672608, 1338778, 2724809, 5745885, 7787510};
   public static final int[] ENDER_SHADOWS = new int[]{327689, 1114655, 1900866};
   public static final int[] ENDER_TONES = new int[]{2818910, 3211376, 5571522, 8526335, 10313705, 11498235, 13674751};
   public static final int[] MONOCHROME_SHADOWS = new int[]{197379, 657930, 1315860};
   public static final int[] MONOCHROME_TONES = new int[]{1842204, 1842204, 3487029, 5197647, 7697781, 10592673, 12895428};

   private TravelopticsImpactFramePresets() {
   }

   public static List<ImpactFramePacket.Frame> sequence(int[] shadows, int[] tones) {
      return List.of(
         ImpactFramePacket.Frame.of(tones[1], shadows[0]).threshold(0.76F).colorBleed(0.3F).aberration(0.3F).streak(0.05F).effectMix(0.55F),
         ImpactFramePacket.Frame.of(tones[3], shadows[1]).threshold(0.66F).softness(0.0F).colorBleed(0.25F).streak(0.15F),
         ImpactFramePacket.Frame.of(tones[4], shadows[1]).threshold(0.62F).softness(0.0F).colorBleed(0.25F).streak(0.2F),
         ImpactFramePacket.Frame.of(10921638, 263172).threshold(0.58F).softness(0.0F).streak(0.44F),
         ImpactFramePacket.Frame.of(shadows[2], tones[5]).threshold(0.42F).softness(0.06F).colorBleed(0.45F).streak(0.2F),
         ImpactFramePacket.Frame.of(shadows[1], tones[6]).threshold(0.34F).softness(0.08F).colorBleed(0.5F).aberration(0.35F).streak(0.3F),
         ImpactFramePacket.Frame.of(tones[2], tones[6]).threshold(0.2F).softness(0.35F).colorBleed(0.4F).effectMix(0.5F)
      );
   }

   public static List<ImpactFramePacket.Frame> sequenceShorter(int[] shadows, int[] tones) {
      return List.of(
         ImpactFramePacket.Frame.of(tones[4], shadows[1]).threshold(0.66F).softness(0.0F).colorBleed(0.3F).streak(0.15F),
         ImpactFramePacket.Frame.of(10921638, 263172).threshold(0.58F).softness(0.0F).streak(0.44F),
         ImpactFramePacket.Frame.of(shadows[1], tones[6]).threshold(0.34F).softness(0.08F).colorBleed(0.5F).aberration(0.35F).streak(0.3F),
         ImpactFramePacket.Frame.of(tones[2], tones[6]).threshold(0.2F).softness(0.35F).colorBleed(0.4F).effectMix(0.5F)
      );
   }
}
