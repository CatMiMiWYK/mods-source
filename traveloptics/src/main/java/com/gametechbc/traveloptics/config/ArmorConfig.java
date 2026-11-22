package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class ArmorConfig {
   public static final ModConfigSpec ARMOR_SPEC;
   public static BooleanValue armorsShouldBeBreakable;
   public static IntValue abyssalHideHelmetArmorValue;
   public static IntValue abyssalHideChestplateArmorValue;
   public static IntValue abyssalHideLeggingsArmorValue;
   public static IntValue abyssalHideBootsArmorValue;
   public static DoubleValue abyssalHideArmorToughness;
   public static IntValue primordialCrestHelmetArmorValue;
   public static IntValue primordialCrestChestplateArmorValue;
   public static IntValue primordialCrestLeggingsArmorValue;
   public static IntValue primordialCrestBootsArmorValue;
   public static DoubleValue primordialCrestArmorToughness;
   public static IntValue tectonicCrestHelmetArmorValue;
   public static IntValue tectonicCrestChestplateArmorValue;
   public static IntValue tectonicCrestLeggingsArmorValue;
   public static IntValue tectonicCrestBootsArmorValue;
   public static DoubleValue tectonicCrestArmorToughness;
   public static IntValue cursedWraithguardHelmetArmorValue;
   public static IntValue cursedWraithguardChestplateArmorValue;
   public static IntValue cursedWraithguardLeggingsArmorValue;
   public static IntValue cursedWraithguardBootsArmorValue;
   public static DoubleValue cursedWraithguardArmorToughness;
   public static IntValue mechanizedExoskeletonHelmetArmorValue;
   public static IntValue mechanizedExoskeletonChestplateArmorValue;
   public static IntValue mechanizedExoskeletonLeggingsArmorValue;
   public static IntValue mechanizedExoskeletonBootsArmorValue;
   public static DoubleValue mechanizedExoskeletonArmorToughness;
   public static IntValue deeplingMageHelmetArmorValue;
   public static IntValue deeplingMageChestplateArmorValue;
   public static IntValue deeplingMageLeggingsArmorValue;
   public static IntValue deeplingMageBootsArmorValue;
   public static DoubleValue deeplingMageArmorToughness;
   public static IntValue forlornHarbingerHelmetArmorValue;
   public static IntValue forlornHarbingerChestplateArmorValue;
   public static IntValue forlornHarbingerLeggingsArmorValue;
   public static IntValue forlornHarbingerBootsArmorValue;
   public static DoubleValue forlornHarbingerArmorToughness;
   public static IntValue riptideSovereignHelmetArmorValue;
   public static IntValue riptideSovereignChestplateArmorValue;
   public static IntValue riptideSovereignLeggingsArmorValue;
   public static IntValue riptideSovereignBootsArmorValue;
   public static DoubleValue riptideSovereignArmorToughness;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder ARMOR_SPEC_BUILDER = new Builder();
      ARMOR_SPEC_BUILDER.comment("This config houses all the armor configuration options || This is currently WIP and doesn't have all the values")
         .push("armors");
      armorsShouldBeBreakable = ARMOR_SPEC_BUILDER.comment("Should End-game armors be breakable || Default: false")
         .define("general.breakable_end_game_armors", false);
      abyssalHideHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Abyssal Hide armor helmet || Default 5")
         .defineInRange("abyssal_hide.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      abyssalHideChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Abyssal Hide armor chestplate || Default 8")
         .defineInRange("abyssal_hide.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      abyssalHideLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Abyssal Hide armor leggings || Default 8")
         .defineInRange("abyssal_hide.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      abyssalHideBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Abyssal Hide armor boots || Default 5")
         .defineInRange("abyssal_hide.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      abyssalHideArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0").defineInRange("abyssal_hide.armor_toughness", 4.0, 0.0, 20.0);
      primordialCrestHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Primordial Crest armor helmet || Default 4")
         .defineInRange("primordial_crest.helmet_armor_value", 4, 1, Integer.MAX_VALUE);
      primordialCrestChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Primordial Crest armor chestplate || Default 8")
         .defineInRange("primordial_crest.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      primordialCrestLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Primordial Crest armor leggings || Default 6")
         .defineInRange("primordial_crest.leggings_armor_value", 6, 1, Integer.MAX_VALUE);
      primordialCrestBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Primordial Crest armor boots || Default 4")
         .defineInRange("primordial_crest.boots_armor_value", 4, 1, Integer.MAX_VALUE);
      primordialCrestArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 1.5").defineInRange("primordial_crest.armor_toughness", 1.5, 0.0, 20.0);
      tectonicCrestHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Tectonic Crest armor helmet || Default 5")
         .defineInRange("tectonic_crest.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      tectonicCrestChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Tectonic Crest armor chestplate || Default 8")
         .defineInRange("tectonic_crest.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      tectonicCrestLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Tectonic Crest armor leggings || Default 8")
         .defineInRange("tectonic_crest.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      tectonicCrestBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Tectonic Crest armor boots || Default 5")
         .defineInRange("tectonic_crest.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      tectonicCrestArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0").defineInRange("tectonic_crest.armor_toughness", 4.0, 0.0, 20.0);
      cursedWraithguardHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Cursed Wraithguard armor helmet || Default 5")
         .defineInRange("cursed_wraithguard.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      cursedWraithguardChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Cursed Wraithguard armor chestplate || Default 8")
         .defineInRange("cursed_wraithguard.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      cursedWraithguardLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Cursed Wraithguard armor leggings || Default 8")
         .defineInRange("cursed_wraithguard.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      cursedWraithguardBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Cursed Wraithguard armor boots || Default 5")
         .defineInRange("cursed_wraithguard.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      cursedWraithguardArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0")
         .defineInRange("cursed_wraithguard.armor_toughness", 4.0, 0.0, 20.0);
      mechanizedExoskeletonHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Mechanized Exoskeleton armor helmet || Default 5")
         .defineInRange("mechanized_exoskeleton.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      mechanizedExoskeletonChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Mechanized Exoskeleton armor chestplate || Default 8")
         .defineInRange("mechanized_exoskeleton.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      mechanizedExoskeletonLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Mechanized Exoskeleton armor leggings || Default 8")
         .defineInRange("mechanized_exoskeleton.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      mechanizedExoskeletonBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Mechanized Exoskeleton armor boots || Default 5")
         .defineInRange("mechanized_exoskeleton.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      mechanizedExoskeletonArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0")
         .defineInRange("mechanized_exoskeleton.armor_toughness", 4.0, 0.0, 20.0);
      deeplingMageHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Deepling Mage armor helmet || Default 3")
         .defineInRange("deepling_mage.helmet_armor_value", 3, 1, Integer.MAX_VALUE);
      deeplingMageChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Deepling Mage armor chestplate || Default 8")
         .defineInRange("deepling_mage.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      deeplingMageLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Deepling Mage armor leggings || Default 6")
         .defineInRange("deepling_mage.leggings_armor_value", 6, 1, Integer.MAX_VALUE);
      deeplingMageBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of Deepling Mage armor boots || Default 3")
         .defineInRange("deepling_mage.boots_armor_value", 3, 1, Integer.MAX_VALUE);
      deeplingMageArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 1.5").defineInRange("deepling_mage.armor_toughness", 1.5, 0.0, 20.0);
      forlornHarbingerHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of helmet || Default 5")
         .defineInRange("forlorn_harbinger.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      forlornHarbingerChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of chestplate || Default 8")
         .defineInRange("forlorn_harbinger.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      forlornHarbingerLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of leggings || Default 8")
         .defineInRange("forlorn_harbinger.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      forlornHarbingerBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of boots || Default 5")
         .defineInRange("forlorn_harbinger.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      forlornHarbingerArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0")
         .defineInRange("forlorn_harbinger.armor_toughness", 4.0, 0.0, 20.0);
      riptideSovereignHelmetArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of helmet || Default 5")
         .defineInRange("riptideSovereign.helmet_armor_value", 5, 1, Integer.MAX_VALUE);
      riptideSovereignChestplateArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of chestplate || Default 8")
         .defineInRange("riptideSovereign.chestplate_armor_value", 8, 1, Integer.MAX_VALUE);
      riptideSovereignLeggingsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of leggings || Default 8")
         .defineInRange("riptideSovereign.leggings_armor_value", 8, 1, Integer.MAX_VALUE);
      riptideSovereignBootsArmorValue = ARMOR_SPEC_BUILDER.comment("Armor value of boots || Default 5")
         .defineInRange("riptideSovereign.boots_armor_value", 5, 1, Integer.MAX_VALUE);
      riptideSovereignArmorToughness = ARMOR_SPEC_BUILDER.comment("Toughness || Default 4.0").defineInRange("riptideSovereign.armor_toughness", 4.0, 0.0, 20.0);
      ARMOR_SPEC_BUILDER.pop();
      ARMOR_SPEC = ARMOR_SPEC_BUILDER.build();
   }
}
