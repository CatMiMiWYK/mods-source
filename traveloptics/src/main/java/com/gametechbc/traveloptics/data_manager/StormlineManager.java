package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class StormlineManager {
   public static final int MAX_STORMLINE_POINTS = 400;
   public static final int MAX_RANK = 5;
   public static final int AQUA_DAMAGE_GAIN = 20;
   public static final int LIGHTNING_DAMAGE_GAIN = 10;
   public static final int[] RANK_THRESHOLDS = new int[]{0, 40, 120, 240, 400};
   private static final float[] RANK_MULTIPLIERS = new float[]{1.0F, 1.05F, 1.1F, 1.15F, 1.35F};
   public static final String[] RANK_NAMES = new String[]{"Initiate", "Emergent", "Prime", "Ascendant", "Sovereign"};
   private static final String STORMLINE_TAG = "Stormline";

   public static int getStormline(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("Stormline") ? TOItemData.get(stack).getInt("Stormline") : 0;
   }

   public static void setStormline(ItemStack stack, int points) {
      int cappedPoints = Math.max(0, Math.min(points, 400));
      TOItemData.update(stack, tag -> tag.putInt("Stormline", cappedPoints));
   }

   public static void addStormline(ItemStack stack, Player player, int amount) {
      int currentPoints = getStormline(stack);
      int newPoints = Math.min(currentPoints + amount, 400);
      setStormline(stack, newPoints);
      int oldRank = calculateRank(currentPoints);
      int newRank = calculateRank(newPoints);
      if (newRank > oldRank) {
         onRankUp(player, newRank);
      }
   }

   public static void addFromAquaDamage(ItemStack stack, Player player) {
      addStormline(stack, player, 20);
   }

   public static void addFromLightningDamage(ItemStack stack, Player player) {
      addStormline(stack, player, 10);
   }

   public static int getCurrentRank(ItemStack stack) {
      return calculateRank(getStormline(stack));
   }

   private static int calculateRank(int points) {
      for (int rank = 5; rank >= 1; rank--) {
         if (points >= RANK_THRESHOLDS[rank - 1]) {
            return rank;
         }
      }

      return 1;
   }

   public static String getRankName(ItemStack stack) {
      return RANK_NAMES[getCurrentRank(stack) - 1];
   }

   public static int[] getRankProgress(ItemStack stack) {
      int points = getStormline(stack);
      int rank = calculateRank(points);
      int rankStart = RANK_THRESHOLDS[rank - 1];
      int currentProgress = points - rankStart;
      int requiredForNext = rank < 5 ? RANK_THRESHOLDS[rank] - rankStart : 0;
      return new int[]{currentProgress, requiredForNext};
   }

   public static boolean decreaseRank(ItemStack stack, Player player) {
      int currentPoints = getStormline(stack);
      int currentRank = calculateRank(currentPoints);
      if (currentRank <= 1 && currentPoints == 0) {
         return false;
      } else if (currentRank <= 1) {
         setStormline(stack, 0);
         onRankDown(player, 1);
         return true;
      } else {
         int newRank = currentRank - 1;
         setStormline(stack, RANK_THRESHOLDS[newRank - 1]);
         onRankDown(player, newRank);
         return true;
      }
   }

   private static float getDamageMultiplier(ItemStack stack, boolean halveBonus) {
      float multiplier = RANK_MULTIPLIERS[getCurrentRank(stack) - 1];
      return halveBonus ? 1.0F + (multiplier - 1.0F) / 2.0F : multiplier;
   }

   public static float getAquaDamageMultiplier(ItemStack stack) {
      return getDamageMultiplier(stack, false);
   }

   public static float getLightningDamageMultiplier(ItemStack stack) {
      return getDamageMultiplier(stack, true);
   }

   private static void onRankUp(Player player, int newRank) {
   }

   private static void onRankDown(Player player, int newRank) {
      if (!player.level().isClientSide) {
         String rankName = RANK_NAMES[newRank - 1];
         player.displayClientMessage(Component.literal("\ud83c\udf0a Stormline Rank Lost: " + rankName).withStyle(ChatFormatting.RED), true);
      }
   }
}
