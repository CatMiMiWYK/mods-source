package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class WeaponConfig {
   public static final ModConfigSpec WEAPON;
   public static BooleanValue weaponsShouldBeBreakable;
   public static IntValue abyssalTidecallerDurability;
   public static DoubleValue abyssalTidecallerDamageMultiplier;
   public static DoubleValue abyssalTidecallerAttackSpeedMultiplier;
   public static DoubleValue abyssalTidecallerEldritchSpellPowerMultiplier;
   public static DoubleValue abyssalTidecallerEnderSpellPowerMultiplier;
   public static DoubleValue abyssalTidecallerCastTimeReductionMultiplier;
   public static IntValue flamesOfEldritchDurability;
   public static DoubleValue flamesOfEldritchDamageMultiplier;
   public static DoubleValue flamesOfEldritchAttackSpeedMultiplier;
   public static DoubleValue flamesOfEldritchEldritchSpellPowerMultiplier;
   public static DoubleValue flamesOfEldritchFireSpellPowerMultiplier;
   public static DoubleValue flamesOfEldritchCooldownReductionMultiplier;
   public static IntValue harbingersWrathDurability;
   public static DoubleValue harbingersWrathDamageMultiplier;
   public static DoubleValue harbingersWrathAttackSpeedMultiplier;
   public static DoubleValue harbingersWrathLightningSpellPowerMultiplier;
   public static DoubleValue harbingersWrathCooldownReductionMultiplier;
   public static IntValue scourgeSandsDurability;
   public static DoubleValue scourgeSandsDamageMultiplier;
   public static DoubleValue scourgeSandsAttackSpeedMultiplier;
   public static DoubleValue scourgeSandsEvocationSpellPowerMultiplier;
   public static DoubleValue scourgeSandsNatureSpellPowerMultiplier;
   public static DoubleValue scourgeSandsCooldownReductionMultiplier;
   public static IntValue thornsOblivionDurability;
   public static DoubleValue thornsOblivionDamageMultiplier;
   public static DoubleValue thornsOblivionAttackSpeedMultiplier;
   public static DoubleValue thornsOblivionNatureSpellPowerMultiplier;
   public static DoubleValue thornsOblivionEnderSpellPowerMultiplier;
   public static DoubleValue thornsOblivionMaxManaMultiplier;
   public static IntValue voidstrikeReaperDurability;
   public static DoubleValue voidstrikeReaperDamageMultiplier;
   public static DoubleValue voidstrikeReaperAttackSpeedMultiplier;
   public static DoubleValue voidstrikeReaperEnderSpellPowerMultiplier;
   public static DoubleValue voidstrikeReaperMaxManaMultiplier;
   public static IntValue cursedWraithbladeDurability;
   public static DoubleValue cursedWraithbladeDamageMultiplier;
   public static DoubleValue cursedWraithbladeAttackSpeedMultiplier;
   public static DoubleValue cursedWraithbladeIceSpellPowerMultiplier;
   public static DoubleValue cursedWraithbladeEldritchSpellPowerMultiplier;
   public static DoubleValue cursedWraithbladeMaxManaMultiplier;
   public static IntValue infernalDevastatorDurability;
   public static DoubleValue infernalDevastatorDamageMultiplier;
   public static DoubleValue infernalDevastatorAttackSpeedMultiplier;
   public static DoubleValue infernalDevastatorFireSpellPowerMultiplier;
   public static DoubleValue infernalDevastatorMaxManaMultiplier;
   public static DoubleValue infernalDevastatorBlazingSalvoDamageMultiplier;
   public static IntValue gauntletOfExtinctionDurability;
   public static DoubleValue gauntletOfExtinctionDamageMultiplier;
   public static DoubleValue gauntletOfExtinctionAttackSpeedMultiplier;
   public static DoubleValue gauntletOfExtinctionFireSpellPowerMultiplier;
   public static DoubleValue gauntletOfExtinctionCastTimeReductionMultiplier;
   public static DoubleValue gauntletOfExtinctionPrimevalDevourDamageMultiplier;
   public static IntValue mechanizedWraithbladeDurability;
   public static DoubleValue mechanizedWraithbladeDamageMultiplier;
   public static DoubleValue mechanizedWraithbladeAttackSpeedMultiplier;
   public static DoubleValue mechanizedWraithbladeLightningSpellPowerMultiplier;
   public static DoubleValue mechanizedWraithbladeCastTimeReductionMultiplier;
   public static DoubleValue mechanizedWraithbladePlasmaOverdriveDamageMultiplier;
   public static IntValue theObliteratorDurability;
   public static DoubleValue theObliteratorDamageMultiplier;
   public static DoubleValue theObliteratorAttackSpeedMultiplier;
   public static DoubleValue theObliteratorEldritchSpellPowerMultiplier;
   public static DoubleValue theObliteratorEnderSpellPowerMultiplier;
   public static DoubleValue theObliteratorCooldownReductionMultiplier;
   public static DoubleValue theObliteratorOblivionRayDamageMultiplier;
   public static IntValue eternalMaelstromDurability;
   public static DoubleValue eternalMaelstromDamageMultiplier;
   public static DoubleValue eternalMaelstromAquaSpellPowerMultiplier;
   public static DoubleValue eternalMaelstromManaRegenMultiplier;
   public static DoubleValue eternalMaelstromBoltstrikeDamageMultiplier;
   public static IntValue stellothornDurability;
   public static DoubleValue stellothornDamageMultiplier;
   public static DoubleValue stellothornAttackSpeedMultiplier;
   public static DoubleValue stellothornEldritchSpellPowerMultiplier;
   public static DoubleValue stellothornEnderSpellPowerMultiplier;
   public static DoubleValue stellothornCastTimeReductionMultiplier;
   public static DoubleValue stellothornCloneDamageMultiplier;
   public static IntValue galenicPolarizerDurability;
   public static DoubleValue galenicPolarizerDamageMultiplier;
   public static DoubleValue galenicPolarizerAttackSpeedMultiplier;
   public static DoubleValue galenicPolarizerLightningSpellPowerMultiplier;
   public static DoubleValue galenicPolarizerCooldownReductionMultiplier;
   public static IntValue chargedSandsDurability;
   public static DoubleValue chargedSandsDamageMultiplier;
   public static DoubleValue chargedSandsAttackSpeedMultiplier;
   public static DoubleValue chargedSandsLightningSpellPowerMultiplier;
   public static DoubleValue chargedSandsHolySpellPowerMultiplier;
   public static DoubleValue chargedSandsMaxManaMultiplier;
   public static DoubleValue chargedSandsArcStormDamageMultiplier;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder WEAPON_BUILDER = new Builder();
      WEAPON_BUILDER.comment("Configs for weapons that currently mod has to offer and can be found in survival").push("current_weapons");
      weaponsShouldBeBreakable = WEAPON_BUILDER.comment("Should End-game weapons be breakable || Default: false")
         .define("general.breakable_end_game_weapons", false);
      abyssalTidecallerDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("abyssal_tidecaller.durability", 2250, 1, Integer.MAX_VALUE);
      abyssalTidecallerDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Base: 21.0 || Default 1.0")
         .defineInRange("abyssal_tidecaller.damage_multiplier", 1.0, 0.0, 10.0);
      abyssalTidecallerAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Base: -3.0 || Default 1.0")
         .defineInRange("abyssal_tidecaller.attack_speed_multiplier", 1.0, 0.0, 10.0);
      abyssalTidecallerEldritchSpellPowerMultiplier = WEAPON_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Base: 0.10 || Default 1.0")
         .defineInRange("abyssal_tidecaller.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      abyssalTidecallerEnderSpellPowerMultiplier = WEAPON_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Base: 0.10 || Default 1.0")
         .defineInRange("abyssal_tidecaller.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      abyssalTidecallerCastTimeReductionMultiplier = WEAPON_BUILDER.comment("Cast Time Reduction Multiplier || ADD_MULTIPLIED_BASE || Base: 0.10 || Default 1.0")
         .defineInRange("abyssal_tidecaller.cast_time_reduction_multiplier", 1.0, 0.0, 10.0);
      flamesOfEldritchDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("flames_of_eldritch.durability", 2250, 1, Integer.MAX_VALUE);
      flamesOfEldritchDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("flames_of_eldritch.damage_multiplier", 1.0, 0.0, 10.0);
      flamesOfEldritchAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("flames_of_eldritch.attack_speed_multiplier", 1.0, 0.0, 10.0);
      flamesOfEldritchEldritchSpellPowerMultiplier = WEAPON_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("flames_of_eldritch.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      flamesOfEldritchFireSpellPowerMultiplier = WEAPON_BUILDER.comment("Fire Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("flames_of_eldritch.fire_spell_power_multiplier", 1.0, 0.0, 10.0);
      flamesOfEldritchCooldownReductionMultiplier = WEAPON_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("flames_of_eldritch.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      harbingersWrathDurability = WEAPON_BUILDER.comment("Durability || Default 2250").defineInRange("harbingers_wrath.durability", 2250, 1, Integer.MAX_VALUE);
      harbingersWrathDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("harbingers_wrath.damage_multiplier", 1.0, 0.0, 10.0);
      harbingersWrathAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("harbingers_wrath.attack_speed_multiplier", 1.0, 0.0, 10.0);
      harbingersWrathLightningSpellPowerMultiplier = WEAPON_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("harbingers_wrath.lightning_spell_power_multiplier", 1.0, 0.0, 10.0);
      harbingersWrathCooldownReductionMultiplier = WEAPON_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("harbingers_wrath.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      scourgeSandsDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("scourge_of_the_sands.durability", 2250, 1, Integer.MAX_VALUE);
      scourgeSandsDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("scourge_of_the_sands.damage_multiplier", 1.0, 0.0, 10.0);
      scourgeSandsAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("scourge_of_the_sands.attack_speed_multiplier", 1.0, 0.0, 10.0);
      scourgeSandsEvocationSpellPowerMultiplier = WEAPON_BUILDER.comment("Evocation Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("scourge_of_the_sands.evocation_spell_power_multiplier", 1.0, 0.0, 10.0);
      scourgeSandsNatureSpellPowerMultiplier = WEAPON_BUILDER.comment("Nature Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("scourge_of_the_sands.nature_spell_power_multiplier", 1.0, 0.0, 10.0);
      scourgeSandsCooldownReductionMultiplier = WEAPON_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("scourge_of_the_sands.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      thornsOblivionDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("thorns_of_oblivion.durability", 2250, 1, Integer.MAX_VALUE);
      thornsOblivionDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("thorns_of_oblivion.damage_multiplier", 1.0, 0.0, 10.0);
      thornsOblivionAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("thorns_of_oblivion.attack_speed_multiplier", 1.0, 0.0, 10.0);
      thornsOblivionNatureSpellPowerMultiplier = WEAPON_BUILDER.comment("Nature Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("thorns_of_oblivion.nature_spell_power_multiplier", 1.0, 0.0, 10.0);
      thornsOblivionEnderSpellPowerMultiplier = WEAPON_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("thorns_of_oblivion.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      thornsOblivionMaxManaMultiplier = WEAPON_BUILDER.comment("Max Mana Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("thorns_of_oblivion.max_mana_multiplier", 1.0, 0.0, 10.0);
      voidstrikeReaperDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("voidstrike_reaper.durability", 2250, 1, Integer.MAX_VALUE);
      voidstrikeReaperDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("voidstrike_reaper.damage_multiplier", 1.0, 0.0, 10.0);
      voidstrikeReaperAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("voidstrike_reaper.attack_speed_multiplier", 1.0, 0.0, 10.0);
      voidstrikeReaperEnderSpellPowerMultiplier = WEAPON_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("voidstrike_reaper.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      voidstrikeReaperMaxManaMultiplier = WEAPON_BUILDER.comment("Max Mana Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("voidstrike_reaper.max_mana_multiplier", 1.0, 0.0, 10.0);
      cursedWraithbladeDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("cursed_wraithblade.durability", 2250, 1, Integer.MAX_VALUE);
      cursedWraithbladeDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Base: 19.0 || Default 1.0")
         .defineInRange("cursed_wraithblade.damage_multiplier", 1.0, 0.0, 10.0);
      cursedWraithbladeAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Base: -2.8 || Default 1.0")
         .defineInRange("cursed_wraithblade.attack_speed_multiplier", 1.0, 0.0, 10.0);
      cursedWraithbladeIceSpellPowerMultiplier = WEAPON_BUILDER.comment("Ice Spell Power Multiplier || ADD_MULTIPLIED_BASE || Base: 0.15 || Default 1.0")
         .defineInRange("cursed_wraithblade.ice_spell_power_multiplier", 1.0, 0.0, 10.0);
      cursedWraithbladeEldritchSpellPowerMultiplier = WEAPON_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Base: 0.05 || Default 1.0")
         .defineInRange("cursed_wraithblade.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      cursedWraithbladeMaxManaMultiplier = WEAPON_BUILDER.comment("Max Mana Multiplier || ADD_MULTIPLIED_BASE || Base: 0.20 || Default 1.0")
         .defineInRange("cursed_wraithblade.max_mana_multiplier", 1.0, 0.0, 10.0);
      infernalDevastatorDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("infernal_devastator.durability", 2250, 1, Integer.MAX_VALUE);
      infernalDevastatorDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("infernal_devastator.damage_multiplier", 1.0, 0.0, 10.0);
      infernalDevastatorAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("infernal_devastator.attack_speed_multiplier", 1.0, 0.0, 10.0);
      infernalDevastatorFireSpellPowerMultiplier = WEAPON_BUILDER.comment("Fire Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("infernal_devastator.fire_spell_power_multiplier", 1.0, 0.0, 10.0);
      infernalDevastatorMaxManaMultiplier = WEAPON_BUILDER.comment("Max Mana Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("infernal_devastator.max_mana_multiplier", 1.0, 0.0, 10.0);
      infernalDevastatorBlazingSalvoDamageMultiplier = WEAPON_BUILDER.comment("Blazing Salvo damage multiplier || Default 1.0")
         .defineInRange("infernal_devastator.blazing_salvo_multiplier", 1.0, 1.0, 5.0);
      gauntletOfExtinctionDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("gauntlet_of_extinction.durability", 2250, 1, Integer.MAX_VALUE);
      gauntletOfExtinctionDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("gauntlet_of_extinction.damage_multiplier", 1.0, 0.0, 10.0);
      gauntletOfExtinctionAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("gauntlet_of_extinction.attack_speed_multiplier", 1.0, 0.0, 10.0);
      gauntletOfExtinctionFireSpellPowerMultiplier = WEAPON_BUILDER.comment("Fire Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("gauntlet_of_extinction.fire_spell_power_multiplier", 1.0, 0.0, 10.0);
      gauntletOfExtinctionCastTimeReductionMultiplier = WEAPON_BUILDER.comment("Cast Time Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("gauntlet_of_extinction.cast_time_reduction_multiplier", 1.0, 0.0, 10.0);
      gauntletOfExtinctionPrimevalDevourDamageMultiplier = WEAPON_BUILDER.comment(
            "Primeval Devour damage multiplier || Default 1 || WARNING: Use Integer Values! values that are not integer like 1.2 will be converted into integer anyways!"
         )
         .defineInRange("gauntlet_of_extinction.primeval_devour_multiplier", 1.0, 1.0, 5.0);
      mechanizedWraithbladeDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("mechanized_wraithblade.durability", 2250, 1, Integer.MAX_VALUE);
      mechanizedWraithbladeDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("mechanized_wraithblade.damage_multiplier", 1.0, 0.0, 10.0);
      mechanizedWraithbladeAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("mechanized_wraithblade.attack_speed_multiplier", 1.0, 0.0, 10.0);
      mechanizedWraithbladeLightningSpellPowerMultiplier = WEAPON_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("mechanized_wraithblade.lightning_spell_power_multiplier", 1.0, 0.0, 10.0);
      mechanizedWraithbladeCastTimeReductionMultiplier = WEAPON_BUILDER.comment("Cast Time Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("mechanized_wraithblade.cast_time_reduction_multiplier", 1.0, 0.0, 10.0);
      mechanizedWraithbladePlasmaOverdriveDamageMultiplier = WEAPON_BUILDER.comment("Plasma Overdrive damage multiplier || Default 1.0")
         .defineInRange("mechanized_wraithblade.plasma_overdrive_multiplier", 1.0, 1.0, 5.0);
      theObliteratorDurability = WEAPON_BUILDER.comment("Durability || Default 2250").defineInRange("the_obliterator.durability", 2250, 1, Integer.MAX_VALUE);
      theObliteratorDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("the_obliterator.damage_multiplier", 1.0, 0.0, 10.0);
      theObliteratorAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("the_obliterator.attack_speed_multiplier", 1.0, 0.0, 10.0);
      theObliteratorEldritchSpellPowerMultiplier = WEAPON_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("the_obliterator.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      theObliteratorEnderSpellPowerMultiplier = WEAPON_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("the_obliterator.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      theObliteratorCooldownReductionMultiplier = WEAPON_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("the_obliterator.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      theObliteratorOblivionRayDamageMultiplier = WEAPON_BUILDER.comment("Oblivion Ray damage multiplier || Default 1.0")
         .defineInRange("the_obliterator.oblivion_ray_multiplier", 1.0, 1.0, 5.0);
      eternalMaelstromDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("trident_of_the_eternal_maelstrom.durability", 2250, 1, Integer.MAX_VALUE);
      eternalMaelstromDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("trident_of_the_eternal_maelstrom.damage_multiplier", 1.0, 0.0, 10.0);
      eternalMaelstromAquaSpellPowerMultiplier = WEAPON_BUILDER.comment("Aqua Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("trident_of_the_eternal_maelstrom.aqua_spell_power_multiplier", 1.0, 0.0, 10.0);
      eternalMaelstromManaRegenMultiplier = WEAPON_BUILDER.comment("Mana Regen Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("trident_of_the_eternal_maelstrom.mana_regen_multiplier", 1.0, 0.0, 10.0);
      eternalMaelstromBoltstrikeDamageMultiplier = WEAPON_BUILDER.comment("Boltstrike damage multiplier || Default 1.0")
         .defineInRange("trident_of_the_eternal_maelstrom.boltstrike_multiplier", 1.0, 1.0, 5.0);
      stellothornDurability = WEAPON_BUILDER.comment("Durability || Default 3000").defineInRange("stellothorn.durability", 3000, 1, Integer.MAX_VALUE);
      stellothornDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0").defineInRange("stellothorn.damage_multiplier", 1.0, 0.0, 10.0);
      stellothornAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("stellothorn.attack_speed_multiplier", 1.0, 0.0, 10.0);
      stellothornEldritchSpellPowerMultiplier = WEAPON_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stellothorn.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      stellothornEnderSpellPowerMultiplier = WEAPON_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stellothorn.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      stellothornCastTimeReductionMultiplier = WEAPON_BUILDER.comment("Cast Time Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stellothorn.cast_time_reduction_multiplier", 1.0, 0.0, 10.0);
      stellothornCloneDamageMultiplier = WEAPON_BUILDER.comment("Spectral Guillotine damage multiplier || Default 1.0")
         .defineInRange("stellothorn.spectral_guillotine_multiplier", 1.0, 1.0, 5.0);
      galenicPolarizerDurability = WEAPON_BUILDER.comment("Durability || Default 2250")
         .defineInRange("galenicPolarizer.galenicPolarizerDurability", 2250, 1, Integer.MAX_VALUE);
      galenicPolarizerDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("galenicPolarizer.galenicPolarizerDamageMultiplier", 1.0, 0.0, 10.0);
      galenicPolarizerAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("galenicPolarizer.galenicPolarizerAttackSpeedMultiplier", 1.0, 0.0, 10.0);
      galenicPolarizerLightningSpellPowerMultiplier = WEAPON_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("galenicPolarizer.galenicPolarizerLightningSpellPowerMultiplier", 1.0, 0.0, 10.0);
      galenicPolarizerCooldownReductionMultiplier = WEAPON_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("galenicPolarizer.galenicPolarizerCooldownReductionMultiplier", 1.0, 0.0, 10.0);
      chargedSandsDurability = WEAPON_BUILDER.comment("Durability || Default 2250").defineInRange("charged_sands.durability", 2250, 1, Integer.MAX_VALUE);
      chargedSandsDamageMultiplier = WEAPON_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("charged_sands.damage_multiplier", 1.0, 0.0, 10.0);
      chargedSandsAttackSpeedMultiplier = WEAPON_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("charged_sands.attack_speed_multiplier", 1.0, 0.0, 10.0);
      chargedSandsLightningSpellPowerMultiplier = WEAPON_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("charged_sands.lightning_spell_power_multiplier", 1.0, 0.0, 10.0);
      chargedSandsHolySpellPowerMultiplier = WEAPON_BUILDER.comment("Holy Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("charged_sands.holy_spell_power_multiplier", 1.0, 0.0, 10.0);
      chargedSandsMaxManaMultiplier = WEAPON_BUILDER.comment("Max Mana Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("charged_sands.max_mana_multiplier", 1.0, 0.0, 10.0);
      chargedSandsArcStormDamageMultiplier = WEAPON_BUILDER.comment("Arc-Storm damage multiplier || Default 1.0")
         .defineInRange("charged_sands.ArcStormDamageMultiplier", 1.0, 1.0, 5.0);
      WEAPON_BUILDER.pop();
      WEAPON = WEAPON_BUILDER.build();
   }
}
