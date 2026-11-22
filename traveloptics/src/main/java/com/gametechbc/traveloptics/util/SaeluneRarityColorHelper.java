package com.gametechbc.traveloptics.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class SaeluneRarityColorHelper {
   private static final int LUNA = 12172772;
   private static final int NATURE = 7591680;
   private static final int FIRE = 16746269;
   private static final int AQUA = 7787510;
   private static final long CYCLE_MS = 6000L;

   public static MutableComponent createSaeluneGradient(String text) {
      MutableComponent result = Component.literal("");
      long currentTime = System.currentTimeMillis();
      float cycleTime = (float)(currentTime % 6000L) / 6000.0F;
      int length = text.length();

      for (int i = 0; i < length; i++) {
         float charOffset = (float)i / (float)Math.max(1, length - 1);
         int color = getSaeluneColor(cycleTime, charOffset);
         result.append(Component.literal(String.valueOf(text.charAt(i))).setStyle(Style.EMPTY.withColor(color)));
      }

      return result;
   }

   private static int getSaeluneColor(float cycleTime, float charOffset) {
      float shifted = (cycleTime + charOffset * 0.12F) % 1.0F;
      float segment = shifted * 3.0F;
      int elementIndex = (int)segment;
      float t = segment - (float)elementIndex;
      float blend = Math.max(0.0F, Math.min(1.0F, (float)Math.sin((double)t * Math.PI)));

      int elementColor = switch (elementIndex % 3) {
         case 0 -> 7591680;
         case 1 -> 16746269;
         default -> 7787510;
      };
      return interpolateColor(12172772, elementColor, blend * 0.85F);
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
