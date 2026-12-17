package net.yiran.jeitetra.effect;

import java.util.Arrays;
import java.util.List;
import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.effect.ItemEffect;

public class ItemEffectLangHelper {
   public static List<String> prefixs = Arrays.asList("tetra.stats.", "tetra.stats.toolbelt.", "tetra.stats.bow.", "tetra.stats.holo.", "tetra.stats.tool.");
   public static List<String> suffixs = Arrays.asList(".tooltip", ".tooltip_short");

   public static String getDisplayKey(ItemEffect itemEffect) {
      String effect = itemEffect.getKey();
      String effect3 = effect.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();

      for (String prefix : prefixs) {
         if (I18nWrapper.exists(prefix + effect)) {
            return prefix + effect;
         }

         if (I18nWrapper.exists(prefix + effect3)) {
            return prefix + effect3;
         }
      }

      return "tetra.stats." + effect;
   }

   public static String getDescKey(ItemEffect itemEffect) {
      String effect = itemEffect.getKey();
      String effect3 = effect.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
      if (I18nWrapper.exists("jeitetra.effect." + effect + ".desc")) {
         return "jeitetra.effect." + effect + ".desc";
      } else {
         for (String prefix : prefixs) {
            for (String suffix : suffixs) {
               if (I18nWrapper.exists(prefix + effect + suffix)) {
                  return prefix + effect + suffix;
               }

               if (I18nWrapper.exists(prefix + effect3 + suffix)) {
                  return prefix + effect3 + suffix;
               }
            }
         }

         return "jeitetra.effect." + effect + ".desc";
      }
   }
}
