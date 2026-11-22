package com.gametechbc.traveloptics.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class AquaticRarityColorHelper {
   private static final int AQUATIC_BLUE = 5745885;
   private static final int DEFAULT_COLOR = 11184810;

   public static MutableComponent createSeaWaveGradient(String text) {
      MutableComponent result = Component.literal("");
      long currentTime = System.currentTimeMillis();
      float waveTime = (float)(currentTime % 3000L) / 3000.0F;
      int length = text.length();

      for (int i = 0; i < length; i++) {
         char c = text.charAt(i);
         float waterLevel = getWaterLevel((float)i, length, waveTime);
         int color = interpolateColor(5745885, 11184810, waterLevel);
         result.append(Component.literal(String.valueOf(c)).setStyle(Style.EMPTY.withColor(color)));
      }

      return result;
   }

   private static float getWaterLevel(float charIndex, int totalLength, float time) {
      float wave = getWave(charIndex, totalLength, time);
      float baselineWaterLevel = 0.4F;
      float waveHeight = 0.35F;
      float waterLevel = baselineWaterLevel + wave * waveHeight;
      return Math.min(1.0F, Math.max(0.0F, waterLevel));
   }

   private static float getWave(float charIndex, int totalLength, float time) {
      float position = charIndex / (float)Math.max(1, totalLength - 1);
      float wavePhase = (position + time) % 1.0F;
      float wave = (float)(Math.sin((double)wavePhase * Math.PI * 2.0) * 0.5 + 0.5);
      return (float)Math.pow((double)wave, 1.8);
   }

   private static int interpolateColor(int color1, int color2, float ratio) {
      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int r1 = color1 >> 16 & 0xFF;
      int g1 = color1 >> 8 & 0xFF;
      int b1 = color1 & 0xFF;
      int r2 = color2 >> 16 & 0xFF;
      int g2 = color2 >> 8 & 0xFF;
      int b2 = color2 & 0xFF;
      int r = (int)((float)r1 + (float)(r2 - r1) * ratio);
      int g = (int)((float)g1 + (float)(g2 - g1) * ratio);
      int b = (int)((float)b1 + (float)(b2 - b1) * ratio);
      return r << 16 | g << 8 | b;
   }
}
