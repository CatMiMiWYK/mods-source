package com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack;

import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class SystemHackLevels {
   private static final List<SystemHackLevel> LEVELS = new ArrayList<>();

   private SystemHackLevels() {
   }

   private static void define(
      String id, String word, List<String> segments, List<String> fillers, List<Integer> chunks, int gridSize, int bufferSize, int timeSeconds
   ) {
      List<SystemHackLevel.Sequence> sequences = new ArrayList<>();
      int cursor = 0;

      for (int chunk : chunks) {
         sequences.add(new SystemHackLevel.Sequence(List.copyOf(segments.subList(cursor, cursor + chunk))));
         cursor += chunk;
      }

      List<String> pool = new ArrayList<>();

      for (String segment : segments) {
         if (!pool.contains(segment)) {
            pool.add(segment);
         }
      }

      List<String> fillerCodes = new ArrayList<>();

      for (String filler : fillers) {
         if (!segments.contains(filler) && !fillerCodes.contains(filler)) {
            fillerCodes.add(filler);
            pool.add(filler);
         }
      }

      ResourceLocation reward = ResourceLocation.fromNamespaceAndPath("traveloptics", "gameplay/system_hack/" + id);
      LEVELS.add(
         new SystemHackLevel(
            LEVELS.size() + 1, id, word, List.copyOf(sequences), List.copyOf(pool), List.copyOf(fillerCodes), gridSize, bufferSize, timeSeconds, reward
         )
      );
   }

   public static List<SystemHackLevel> all() {
      return Collections.unmodifiableList(LEVELS);
   }

   public static int count() {
      return LEVELS.size();
   }

   public static SystemHackLevel byIndex(int index) {
      return index >= 1 && index <= LEVELS.size() ? LEVELS.get(index - 1) : null;
   }

   static {
      define("saelune", "SAELUNE", List.of("SA", "EL", "UN", "E"), List.of("MO", "NW", "F1"), List.of(2, 2), 5, 6, 20);
      define("nightwarden", "NIGHTWARDEN", List.of("NI", "GH", "TW", "AR", "DE", "N"), List.of("BD", "XR"), List.of(2, 2, 2), 5, 8, 20);
      define("a_false_hope", "A FALSE HOPE", List.of("AF", "AL", "SE", "HO", "PE"), List.of("TR", "US", "Y2"), List.of(2, 3), 6, 8, 30);
      define("pet_da_fox", "PET DA FOX", List.of("PE", "TD", "AF", "OX"), List.of("NT", "HD"), List.of(2, 2), 5, 7, 5);
      define(
         "forever_together", "FOREVER TOGETHER", List.of("FO", "RE", "VE", "RT", "OG", "ET", "HE", "R"), List.of("SL", "NW", "CP"), List.of(3, 3, 2), 6, 12, 30
      );
   }
}
