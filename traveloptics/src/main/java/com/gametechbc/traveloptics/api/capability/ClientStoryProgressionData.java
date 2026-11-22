package com.gametechbc.traveloptics.api.capability;

import com.gametechbc.traveloptics.effects.flames_reborn.FlamesRebornHandler;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientStoryProgressionData {
   private static final Set<ResourceLocation> killedEntityTypes = new HashSet<>();
   private static int echoPullPityCount = 0;
   private static int echoBonusSpellPityCount = 0;
   private static boolean echoLostFiftyFifty = false;
   private static int reversalComboStacks = 0;
   private static boolean fallImmunity = false;
   private static FlamesRebornHandler.RecordedPosition flamesRebornAnchor = null;
   private static float lingeringStrainDamage = 0.0F;
   private static int lingeringStrainInstalments = 0;
   private static final Map<String, Integer> cooldowns = new HashMap<>();

   public static boolean hasKilledEntity(ResourceLocation key) {
      return killedEntityTypes.contains(key);
   }

   public static Set<ResourceLocation> getKilledEntityTypes() {
      return Collections.unmodifiableSet(killedEntityTypes);
   }

   public static int getEchoPullPityCount() {
      return echoPullPityCount;
   }

   public static int getEchoBonusSpellPityCount() {
      return echoBonusSpellPityCount;
   }

   public static boolean hasEchoLostFiftyFifty() {
      return echoLostFiftyFifty;
   }

   public static int getReversalComboStacks() {
      return reversalComboStacks;
   }

   public static boolean hasFallImmunity() {
      return fallImmunity;
   }

   public static int getCooldown(String key) {
      return cooldowns.getOrDefault(key, 0);
   }

   public static boolean isOnCooldown(String key) {
      return cooldowns.containsKey(key);
   }

   public static void tickCooldowns() {
      cooldowns.replaceAll((key, remaining) -> remaining - 1);
      cooldowns.values().removeIf(remaining -> remaining <= 0);
   }

   public static FlamesRebornHandler.RecordedPosition getFlamesRebornAnchor() {
      return flamesRebornAnchor;
   }

   public static boolean hasFlamesRebornAnchor() {
      return flamesRebornAnchor != null;
   }

   public static float getLingeringStrainDamage() {
      return lingeringStrainDamage;
   }

   public static int getLingeringStrainInstalments() {
      return lingeringStrainInstalments;
   }

   public static boolean hasLingeringStrain() {
      return lingeringStrainInstalments > 0;
   }

   public static void handleSync(
      Set<ResourceLocation> killed,
      int pullPityCount,
      int bonusSpellPityCount,
      boolean lostFiftyFifty,
      Map<String, Integer> syncedCooldowns,
      int comboStacks,
      boolean fallImmune,
      FlamesRebornHandler.RecordedPosition anchor,
      float strainDamage,
      int strainInstalments
   ) {
      killedEntityTypes.clear();
      killedEntityTypes.addAll(killed);
      echoPullPityCount = pullPityCount;
      echoBonusSpellPityCount = bonusSpellPityCount;
      echoLostFiftyFifty = lostFiftyFifty;
      reversalComboStacks = comboStacks;
      cooldowns.clear();
      cooldowns.putAll(syncedCooldowns);
      fallImmunity = fallImmune;
      flamesRebornAnchor = anchor;
      lingeringStrainDamage = strainDamage;
      lingeringStrainInstalments = strainInstalments;
   }

   public static void reset() {
      killedEntityTypes.clear();
      echoPullPityCount = 0;
      echoBonusSpellPityCount = 0;
      echoLostFiftyFifty = false;
      reversalComboStacks = 0;
      cooldowns.clear();
      fallImmunity = false;
      flamesRebornAnchor = null;
      lingeringStrainDamage = 0.0F;
      lingeringStrainInstalments = 0;
   }
}
