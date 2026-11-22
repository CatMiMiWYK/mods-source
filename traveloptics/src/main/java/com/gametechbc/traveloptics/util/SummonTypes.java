package com.gametechbc.traveloptics.util;

import com.gametechbc.traveloptics.entity.summons.SummonedAptrgangr;
import com.gametechbc.traveloptics.entity.summons.SummonedAtlatitan;
import com.gametechbc.traveloptics.entity.summons.SummonedClawdian;
import com.gametechbc.traveloptics.entity.summons.SummonedEnderGolem;
import com.gametechbc.traveloptics.entity.summons.SummonedForsaken;
import com.gametechbc.traveloptics.entity.summons.SummonedGumWorm;
import com.gametechbc.traveloptics.entity.summons.SummonedHullbreaker;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedBerserker;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedRevenant;
import com.gametechbc.traveloptics.entity.summons.SummonedKobolediator;
import com.gametechbc.traveloptics.entity.summons.SummonedKoboleton;
import com.gametechbc.traveloptics.entity.summons.SummonedMagnetron;
import com.gametechbc.traveloptics.entity.summons.SummonedTheProwler;
import com.gametechbc.traveloptics.entity.summons.SummonedTheWatcher;
import com.gametechbc.traveloptics.entity.summons.SummonedTremorsaurus;
import com.gametechbc.traveloptics.entity.summons.SummonedVallumraptor;
import com.gametechbc.traveloptics.entity.summons.SummonedWadjet;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import java.util.HashSet;
import java.util.Set;

public class SummonTypes {
   private static final Set<Class<? extends IMagicSummon>> BEHEMOTH_SUMMONS = new HashSet<>();
   private static final Set<Class<? extends IMagicSummon>> ELITE_SUMMONS = new HashSet<>();
   private static final Set<Class<? extends IMagicSummon>> GROUP_SUMMONS = new HashSet<>();

   public static void registerBehemothSummons() {
      BEHEMOTH_SUMMONS.add(SummonedAtlatitan.class);
      BEHEMOTH_SUMMONS.add(SummonedGumWorm.class);
      BEHEMOTH_SUMMONS.add(SummonedForsaken.class);
      BEHEMOTH_SUMMONS.add(SummonedHullbreaker.class);
      BEHEMOTH_SUMMONS.add(SummonedClawdian.class);
   }

   public static void registerEliteSummons() {
      ELITE_SUMMONS.add(SummonedIgnitedBerserker.class);
      ELITE_SUMMONS.add(SummonedIgnitedRevenant.class);
      ELITE_SUMMONS.add(SummonedKobolediator.class);
      ELITE_SUMMONS.add(SummonedAptrgangr.class);
      ELITE_SUMMONS.add(SummonedMagnetron.class);
      ELITE_SUMMONS.add(SummonedEnderGolem.class);
   }

   public static void registerGroupSummons() {
      GROUP_SUMMONS.add(SummonedWadjet.class);
      GROUP_SUMMONS.add(SummonedTheProwler.class);
      GROUP_SUMMONS.add(SummonedTremorsaurus.class);
      GROUP_SUMMONS.add(SummonedKoboleton.class);
      GROUP_SUMMONS.add(SummonedTheWatcher.class);
      GROUP_SUMMONS.add(SummonedVallumraptor.class);
   }

   public static void registerCustomBehemoth(Class<? extends IMagicSummon> summonClass) {
      BEHEMOTH_SUMMONS.add(summonClass);
   }

   public static void registerCustomElite(Class<? extends IMagicSummon> summonClass) {
      ELITE_SUMMONS.add(summonClass);
   }

   public static void registerCustomGroup(Class<? extends IMagicSummon> summonClass) {
      GROUP_SUMMONS.add(summonClass);
   }

   public static Set<Class<? extends IMagicSummon>> getBehemothSummons() {
      return BEHEMOTH_SUMMONS;
   }

   public static Set<Class<? extends IMagicSummon>> getEliteSummons() {
      return ELITE_SUMMONS;
   }

   public static Set<Class<? extends IMagicSummon>> getGroupSummons() {
      return GROUP_SUMMONS;
   }
}
