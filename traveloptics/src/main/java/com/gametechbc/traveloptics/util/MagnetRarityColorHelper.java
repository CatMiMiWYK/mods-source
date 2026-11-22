package com.gametechbc.traveloptics.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class MagnetRarityColorHelper {
   public static MutableComponent createWaveGradient(String text) {
      MutableComponent result = Component.literal("");
      long currentTime = System.currentTimeMillis();
      float waveTime = (float)(currentTime % 3000L) / 3000.0F;
      int length = text.length();

      for (int i = 0; i < length; i++) {
         char c = text.charAt(i);
         float smoothWave = getSmoothWave((float)i, length, waveTime);
         int color = interpolateColor(16711722, 24815, smoothWave);
         result.append(Component.literal(String.valueOf(c)).setStyle(Style.EMPTY.withColor(color)));
      }

      return result;
   }

   private static float getSmoothWave(float i, int length, float waveTime) {
      float charPosition = i / (float)Math.max(1, length - 1);
      float diagonalOffset = charPosition * 0.3F;
      float wavePosition = (charPosition - waveTime + diagonalOffset) % 1.0F;
      if (wavePosition < 0.0F) {
         wavePosition++;
      }

      return (float)(Math.sin((double)wavePosition * Math.PI * 2.0 - (Math.PI / 2)) * 0.5 + 0.5);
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
