package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public class SpellsConfig {
   public static final ModConfigSpec SPELLS_SPEC;
   public static BooleanValue annihilationCauseExplode;
   public static BooleanValue annihilationCauseFire;
   public static DoubleValue aerialCollapseDamageReductionModifier;
   public static BooleanValue abyssalBlastBlockBreaking;
   public static BooleanValue abyssalBlastDealMagicDamage;
   public static BooleanValue deathLaserBlockBreaking;
   public static BooleanValue deathLaserDealMagicDamage;
   public static BooleanValue limitGroupSummons;
   public static BooleanValue limitKaijuSummons;
   public static BooleanValue limitMinibossSummons;
   public static DoubleValue titanlordScepterDamageMultiplier;
   public static DoubleValue titanlordScepterAttackSpeedMultiplier;
   public static DoubleValue titanlordScepterSpellPowerMultiplier;
   public static DoubleValue titanlordScepterCooldownReductionMultiplier;
   public static DoubleValue titanlordScepterManaRegenMultiplier;
   public static BooleanValue titanlordScepterGrantRecast;
   public static DoubleValue wandOfFinalLightDamageMultiplier;
   public static DoubleValue wandOfFinalLightAttackSpeedMultiplier;
   public static DoubleValue wandOfFinalLightEnderSpellPowerMultiplier;
   public static DoubleValue wandOfFinalLightCooldownReductionMultiplier;
   public static DoubleValue wandOfFinalLightCastTimeReductionMultiplier;
   public static DoubleValue stormEmpressStaffDamageMultiplier;
   public static DoubleValue stormEmpressStaffAttackSpeedMultiplier;
   public static DoubleValue stormEmpressStaffAquaSpellPowerMultiplier;
   public static DoubleValue stormEmpressStaffLightningSpellPowerMultiplier;
   public static DoubleValue stormEmpressStaffManaRegenMultiplier;
   public static DoubleValue abyssalSecretsMaxManaMultiplier;
   public static DoubleValue abyssalSecretsEnderSpellPowerMultiplier;
   public static DoubleValue abyssalSecretsEldritchSpellPowerMultiplier;
   public static DoubleValue chroniclesFirelordMaxManaMultiplier;
   public static DoubleValue chroniclesFirelordFireSpellPowerMultiplier;
   public static DoubleValue chroniclesFirelordCooldownReductionMultiplier;
   public static DoubleValue shellboundMaxManaMultiplier;
   public static DoubleValue shellboundCooldownReductionMultiplier;
   public static DoubleValue shellboundNatureSpellPowerMultiplier;
   public static DoubleValue theAccusedCodexMaxManaMultiplier;
   public static DoubleValue theAccusedCodexIceSpellPowerMultiplier;
   public static DoubleValue theAccusedCodexCooldownReductionMultiplier;
   public static DoubleValue crushingDepthMaxManaMultiplier;
   public static DoubleValue crushingDepthAquaSpellPowerMultiplier;
   public static DoubleValue crushingDepthCooldownReductionMultiplier;
   public static DoubleValue wateryWhispersMaxManaMultiplier;
   public static DoubleValue wateryWhispersAquaSpellPowerMultiplier;
   public static DoubleValue wateryWhispersManaRegenMultiplier;
   public static DoubleValue diamanticArchiveMaxManaMultiplier;
   public static DoubleValue diamanticArchiveLightningSpellPowerMultiplier;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder SPELLS_SPEC_BUILDER = new Builder();
      SPELLS_SPEC_BUILDER.comment("This config houses all the extra spell and spell mechanics")
         .comment("If you're looking to change the spell stats instead or disable/enable spells... Go to iron's spellbooks server config file")
         .push("spells");
      annihilationCauseExplode = SPELLS_SPEC_BUILDER.comment("If Annihilation spell can cause blocks to break/create explosion || Default: true")
         .define("annihilation.cause_explosion", true);
      annihilationCauseFire = SPELLS_SPEC_BUILDER.comment(
            "If Annihilation spell can cause fire || Automatically disabled if cause_explosion is disabled || Default: true"
         )
         .define("annihilation.cause_fire", true);
      aerialCollapseDamageReductionModifier = SPELLS_SPEC_BUILDER.comment(
            "Should bosses take less percent-based damage from Aerial Collapse? || less than 1.0 will make them take less damage || Default 1.0"
         )
         .defineInRange("aerial_collapse.bosses_take_less_damage", 1.0, 0.1, 1.0);
      deathLaserBlockBreaking = SPELLS_SPEC_BUILDER.comment("Should DeathLaser break blocks || Default: true").define("death_laser.should_break_blocks", true);
      deathLaserDealMagicDamage = SPELLS_SPEC_BUILDER.comment(
            "Should DeathLaser spell deal magic damage (default boss behavior/Ignore armor/less integration with spell power & resist attributes) || Default: false"
         )
         .define("death_laser.should_deal_magic_damage", false);
      abyssalBlastBlockBreaking = SPELLS_SPEC_BUILDER.comment("Should Abyssal Blast break blocks || Default: true")
         .define("abyssal_blast.should_break_blocks", true);
      abyssalBlastDealMagicDamage = SPELLS_SPEC_BUILDER.comment(
            "Should Abyssal Blast spell deal magic damage (default boss behavior/Ignore armor/less integration with spell power & resist attributes) || Default: false"
         )
         .define("abyssal_blast.should_deal_magic_damage", false);
      limitGroupSummons = SPELLS_SPEC_BUILDER.comment("Limit the number of active 'Group' summon spells to one at a time || Default: true")
         .define("summon.limit_group_summon", true);
      limitKaijuSummons = SPELLS_SPEC_BUILDER.comment("Limit the number of active 'Kaiju' summon spells to one at a time || Default: true")
         .define("summon.limit_kaiju_summon", true);
      limitMinibossSummons = SPELLS_SPEC_BUILDER.comment("Limit the number of active 'Miniboss' summon spells to one at a time || Default: true")
         .define("summon.limit_miniboss_summon", true);
      SPELLS_SPEC_BUILDER.pop();
      SPELLS_SPEC_BUILDER.comment("Staff, Spellbooks and other this kind of thing").push("staff_spellbooks");
      titanlordScepterDamageMultiplier = SPELLS_SPEC_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("titanlord_scepter.damage_multiplier", 1.0, 0.0, 10.0);
      titanlordScepterAttackSpeedMultiplier = SPELLS_SPEC_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("titanlord_scepter.attack_speed_multiplier", 1.0, 0.0, 10.0);
      titanlordScepterSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Variant Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("titanlord_scepter.variant_spell_power_multiplier", 1.0, 0.0, 10.0);
      titanlordScepterCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("titanlord_scepter.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      titanlordScepterManaRegenMultiplier = SPELLS_SPEC_BUILDER.comment("Mana Regen Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("titanlord_scepter.mana_regen_multiplier", 1.0, 0.0, 10.0);
      titanlordScepterGrantRecast = SPELLS_SPEC_BUILDER.comment("If Titanlord Scepter should grant a recast to Annihilation spell || Default: true")
         .define("titanlord_scepter.grant_annihilation_recast", true);
      wandOfFinalLightDamageMultiplier = SPELLS_SPEC_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("wand_of_final_light.damage_multiplier", 1.0, 0.0, 10.0);
      wandOfFinalLightAttackSpeedMultiplier = SPELLS_SPEC_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("wand_of_final_light.attack_speed_multiplier", 1.0, 0.0, 10.0);
      wandOfFinalLightEnderSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("wand_of_final_light.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      wandOfFinalLightCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("wand_of_final_light.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      wandOfFinalLightCastTimeReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cast Time Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("wand_of_final_light.cast_time_reduction_multiplier", 1.0, 0.0, 10.0);
      stormEmpressStaffDamageMultiplier = SPELLS_SPEC_BUILDER.comment("Damage Multiplier || Default 1.0")
         .defineInRange("stormEmpressStaff.damage_multiplier", 1.0, 0.0, 10.0);
      stormEmpressStaffAttackSpeedMultiplier = SPELLS_SPEC_BUILDER.comment("Attack Speed Multiplier || Default 1.0")
         .defineInRange("stormEmpressStaff.attack_speed_multiplier", 1.0, 0.0, 10.0);
      stormEmpressStaffAquaSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Aqua Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stormEmpressStaff.aqua_spell_power_multiplier", 1.0, 0.0, 10.0);
      stormEmpressStaffLightningSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stormEmpressStaff.lightning_spell_power_multiplier", 1.0, 0.0, 10.0);
      stormEmpressStaffManaRegenMultiplier = SPELLS_SPEC_BUILDER.comment("Mana Regen Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("stormEmpressStaff.mana_regen_multiplier", 1.0, 0.0, 10.0);
      abyssalSecretsMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("archive_of_abyssal_secrets.max_mana_multiplier", 1.0, 0.0, 10.0);
      abyssalSecretsEnderSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Ender Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("archive_of_abyssal_secrets.ender_spell_power_multiplier", 1.0, 0.0, 10.0);
      abyssalSecretsEldritchSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Eldritch Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("archive_of_abyssal_secrets.eldritch_spell_power_multiplier", 1.0, 0.0, 10.0);
      chroniclesFirelordMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("chronicles_of_the_firelord.max_mana_multiplier", 1.0, 0.0, 10.0);
      chroniclesFirelordFireSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Fire Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("chronicles_of_the_firelord.fire_spell_power_multiplier", 1.0, 0.0, 10.0);
      chroniclesFirelordCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("chronicles_of_the_firelord.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      shellboundMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("shellbound.max_mana_multiplier", 1.0, 0.0, 10.0);
      shellboundCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("shellbound.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      shellboundNatureSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Nature Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("shellbound.nature_spell_power_multiplier", 1.0, 0.0, 10.0);
      theAccusedCodexMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("the_accused_codex.max_mana_multiplier", 1.0, 0.0, 10.0);
      theAccusedCodexCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("the_accused_codex.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      theAccusedCodexIceSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Ice Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("the_accused_codex.ice_spell_power_multiplier", 1.0, 0.0, 10.0);
      crushingDepthMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("codec_of_crushing_depths.max_mana_multiplier", 1.0, 0.0, 10.0);
      crushingDepthCooldownReductionMultiplier = SPELLS_SPEC_BUILDER.comment("Cooldown Reduction Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("codec_of_crushing_depths.cooldown_reduction_multiplier", 1.0, 0.0, 10.0);
      crushingDepthAquaSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Aqua Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("codec_of_crushing_depths.aqua_spell_power_multiplier", 1.0, 0.0, 10.0);
      wateryWhispersMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("guide_to_watery_whispers.max_mana_multiplier", 1.0, 0.0, 10.0);
      wateryWhispersManaRegenMultiplier = SPELLS_SPEC_BUILDER.comment("Mana Regen Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("guide_to_watery_whispers.mana_regen_multiplier", 1.0, 0.0, 10.0);
      wateryWhispersAquaSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Aqua Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("guide_to_watery_whispers.aqua_spell_power_multiplier", 1.0, 0.0, 10.0);
      diamanticArchiveMaxManaMultiplier = SPELLS_SPEC_BUILDER.comment("Max Mana Multiplier || ADD_VALUE || Default 1.0")
         .defineInRange("diamanticArchive.max_mana_multiplier", 1.0, 0.0, 10.0);
      diamanticArchiveLightningSpellPowerMultiplier = SPELLS_SPEC_BUILDER.comment("Lightning Spell Power Multiplier || ADD_MULTIPLIED_BASE || Default 1.0")
         .defineInRange("diamanticArchive.lightning_spell_power_multiplier", 1.0, 0.0, 10.0);
      SPELLS_SPEC_BUILDER.pop();
      SPELLS_SPEC = SPELLS_SPEC_BUILDER.build();
   }
}
