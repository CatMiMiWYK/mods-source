package com.gametechbc.traveloptics.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class EchoRatingTooltipHelper {
   private static final int COLOR_1_A = 8947848;
   private static final int COLOR_1_B = 11184810;
   private static final int COLOR_2_A = 5635925;
   private static final int COLOR_2_B = 8978312;
   private static final int COLOR_3_A = 5592575;
   private static final int COLOR_3_B = 8947967;
   private static final int COLOR_4_A = 12272895;
   private static final int COLOR_4_B = 14522879;
   private static final int COLOR_5_A = 16755200;
   private static final int COLOR_5_B = 16777045;
   private static final int COLOR_6_A = 16720418;
   private static final int COLOR_6_B = 16746632;

   public static MutableComponent buildRatingLine(int stars, float rating) {
      String filled = "★";
      String empty = "☆";
      String ratingText = String.format(" %.1f", rating);

      return switch (stars) {
         case 1 -> buildShine(filled.repeat(1) + empty.repeat(5), ratingText, 8947848, 11184810, 5000);
         case 2 -> buildShine(filled.repeat(2) + empty.repeat(4), ratingText, 5635925, 8978312, 4500);
         case 3 -> buildShine(filled.repeat(3) + empty.repeat(3), ratingText, 5592575, 8947967, 4000);
         case 4 -> buildShine(filled.repeat(4) + empty.repeat(2), ratingText, 12272895, 14522879, 2800);
         case 5 -> buildShine(filled.repeat(5) + empty.repeat(1), ratingText, 16755200, 16777045, 2000);
         case 6 -> buildShine(filled.repeat(6), ratingText, 16720418, 16746632, 1400);
         default -> buildShine(empty.repeat(6), ratingText, 8947848, 11184810, 5000);
      };
   }

   private static MutableComponent buildShine(String stars, String ratingText, int colorA, int colorB, int periodMs) {
      MutableComponent result = Component.literal("");
      long currentTime = System.currentTimeMillis();
      float waveTime = (float)(currentTime % (long)periodMs) / (float)periodMs;
      String full = stars + ratingText;
      int length = full.length();

      for (int i = 0; i < length; i++) {
         char c = full.charAt(i);
         if (c == ' ') {
            result.append(Component.literal(" "));
         } else {
            float t = getSmoothWave(i, length, waveTime);
            result.append(Component.literal(String.valueOf(c)).setStyle(Style.EMPTY.withColor(interpolateColor(colorA, colorB, t))));
         }
      }

      return result;
   }

   private static float getSmoothWave(int i, int length, float waveTime) {
      float charPos = (float)i / (float)Math.max(1, length - 1);
      float wavePos = charPos - waveTime;
      if (wavePos < 0.0F) {
         wavePos++;
      }

      return (float)(Math.sin((double)wavePos * Math.PI * 2.0 - (Math.PI / 2)) * 0.5 + 0.5);
   }

   private static int interpolateColor(int color1, int color2, float ratio) {
      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int r = (int)((float)(color1 >> 16 & 0xFF) + (float)((color2 >> 16 & 0xFF) - (color1 >> 16 & 0xFF)) * ratio);
      int g = (int)((float)(color1 >> 8 & 0xFF) + (float)((color2 >> 8 & 0xFF) - (color1 >> 8 & 0xFF)) * ratio);
      int b = (int)((float)(color1 & 0xFF) + (float)((color2 & 0xFF) - (color1 & 0xFF)) * ratio);
      return r << 16 | g << 8 | b;
   }
}
