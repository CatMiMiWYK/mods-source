package com.gametechbc.traveloptics.api.system_hack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

public final class SystemHackClientData {
   private static int terminalEntityId = -1;
   private static int completedLevels = 0;
   private static final Map<String, List<ItemStack>> LOOT_PREVIEWS = new HashMap<>();

   private SystemHackClientData() {
   }

   public static void link(int entityId, int completed) {
      if (terminalEntityId != entityId) {
         LOOT_PREVIEWS.clear();
      }

      terminalEntityId = entityId;
      completedLevels = completed;
   }

   public static void updateProgress(int entityId, int completed) {
      if (terminalEntityId == entityId) {
         completedLevels = completed;
      }
   }

   public static void clear() {
      terminalEntityId = -1;
      completedLevels = 0;
      LOOT_PREVIEWS.clear();
   }

   public static int getTerminalEntityId() {
      return terminalEntityId;
   }

   public static boolean hasTerminalLink() {
      return terminalEntityId >= 0;
   }

   public static int getCompletedLevels() {
      return completedLevels;
   }

   public static boolean isCompleted(int levelIndex) {
      return levelIndex <= completedLevels;
   }

   public static boolean isUnlocked(int levelIndex) {
      return levelIndex <= completedLevels + 1;
   }

   public static void acceptLootPreviews(int entityId, Map<String, List<ItemStack>> previews) {
      if (terminalEntityId == entityId) {
         LOOT_PREVIEWS.clear();
         previews.forEach((levelId, items) -> LOOT_PREVIEWS.put(levelId, List.copyOf(items)));
      }
   }

   public static List<ItemStack> getLootPreview(String levelId) {
      return LOOT_PREVIEWS.getOrDefault(levelId, List.of());
   }

   public static boolean hasLootPreview(String levelId) {
      return !getLootPreview(levelId).isEmpty();
   }
}
