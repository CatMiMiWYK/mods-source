package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class ClientConfig {
   public static final ModConfigSpec CLIENT_SPEC;
   public static BooleanValue activateScreenShake;
   public static BooleanValue activateScreenFlash;
   public static BooleanValue enableChromaticAberration;
   public static BooleanValue enableImpactFrame;
   public static BooleanValue enableParryImpact;
   public static BooleanValue letBossScreenAutoAdjustUIScale;
   public static BooleanValue inCombatDialogueRightAligned;
   public static IntValue inCombatDialogueVerticalOffset;
   public static BooleanValue armorReplaceXPBars;
   public static IntValue plasmaFuelXOffset;
   public static IntValue plasmaFuelYOffset;
   public static IntValue cursedWraithguardXOffset;
   public static IntValue cursedWraithguardYOffset;
   public static IntValue abyssalHideXOffset;
   public static IntValue abyssalHideYOffset;
   public static IntValue primordialCrestXOffset;
   public static IntValue primordialCrestYOffset;
   public static IntValue tectonicCrestXOffset;
   public static IntValue tectonicCrestYOffset;
   public static IntValue darknessXOffset;
   public static IntValue darknessYOffset;
   public static BooleanValue enableReversalOverlay;
   public static IntValue reversalOverlayXOffset;
   public static IntValue reversalOverlayYOffset;
   public static BooleanValue enableChallengeCompleteBanner;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder CLIENT_SPEC_BUILDER = new Builder();
      CLIENT_SPEC_BUILDER.push("client");
      activateScreenShake = CLIENT_SPEC_BUILDER.comment("Activates this mod's screen shake implementation || Default: true")
         .comment(
            "NOTE: This mod also uses screen shake from other dependencies and I haven't ported all of them to use my new method. So disabling this only disable the screen shake happens cause of this mod. Other mod screen shake that T.O uses will still be active."
         )
         .define("general.activateScreenShake", true);
      armorReplaceXPBars = CLIENT_SPEC_BUILDER.comment("Whether the armor info overlay should replace XP bars || Default: false")
         .define("general.armor_overlay_replace_xp_bars", false);
      letBossScreenAutoAdjustUIScale = CLIENT_SPEC_BUILDER.comment(
            "Controls if the Boss Info Panels should auto scale GUI to 2x when they are opened || GUI revert back to original user settings when Boss Info is closed || Default: true"
         )
         .define("general.letBossScreenAutoAdjustUIScale", true);
      inCombatDialogueRightAligned = CLIENT_SPEC_BUILDER.comment(
            "Aligns the in-combat dialogue overlay to the right side of the screen instead of the left || Default: false"
         )
         .define("in_combat_dialogue.right_aligned", false);
      inCombatDialogueVerticalOffset = CLIENT_SPEC_BUILDER.comment("Vertical offset for the in-combat dialogue overlay || Default: 0")
         .defineInRange("in_combat_dialogue.vertical_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      activateScreenFlash = CLIENT_SPEC_BUILDER.comment("Activates this mod's screen flashing implementation || Default: true")
         .comment(
            "NOTE: This mod also uses screen flash from other dependencies. So disabling this only disable the screen flash happens cause of this mod. Other mod screen flash that T.O uses will still be active, such as Annihilation flash effect."
         )
         .define("general.activateScreenFlash", true);
      enableChromaticAberration = CLIENT_SPEC_BUILDER.comment("Enable chromatic aberration shader effect || Default: true")
         .define("shaders.enable_chromatic_aberration", true);
      enableImpactFrame = CLIENT_SPEC_BUILDER.comment("Enable impact frame shader effect || Default: true").define("shaders.enable_impact_frame", true);
      enableParryImpact = CLIENT_SPEC_BUILDER.comment("Enable parry impact shader effect for Reversal || Default: true")
         .define("shaders.enable_parry_impact", true);
      plasmaFuelXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0").defineInRange("plasma_fuel.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      plasmaFuelYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0").defineInRange("plasma_fuel.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      cursedWraithguardXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0")
         .defineInRange("cursed_wraithguard.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      cursedWraithguardYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0")
         .defineInRange("cursed_wraithguard.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      abyssalHideXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0").defineInRange("abyssal_hide.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      abyssalHideYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0").defineInRange("abyssal_hide.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      tectonicCrestXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0")
         .defineInRange("tectonic_crest.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      tectonicCrestYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0")
         .defineInRange("tectonic_crest.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      primordialCrestXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0")
         .defineInRange("primordial_crest.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      primordialCrestYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0")
         .defineInRange("primordial_crest.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      darknessXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default 0").defineInRange("darkness.x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      darknessYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default 0").defineInRange("darkness.y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      enableReversalOverlay = CLIENT_SPEC_BUILDER.comment("Enable Reversal fancy counter overlay || Default: true")
         .define("overlay.enable_reversal_overlay", true);
      reversalOverlayXOffset = CLIENT_SPEC_BUILDER.comment("X Offset || Default: 0")
         .defineInRange("overlay.reversal_x_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      reversalOverlayYOffset = CLIENT_SPEC_BUILDER.comment("Y Offset || Default: 0")
         .defineInRange("overlay.reversal_y_offset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
      enableChallengeCompleteBanner = CLIENT_SPEC_BUILDER.comment("Enable the challenge complete banner overlay || Default: true")
         .define("overlay.enable_challenge_complete_banner", true);
      CLIENT_SPEC_BUILDER.pop();
      CLIENT_SPEC = CLIENT_SPEC_BUILDER.build();
   }
}
