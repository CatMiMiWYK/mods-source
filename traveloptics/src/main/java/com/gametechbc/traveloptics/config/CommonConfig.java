package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import java.util.Collections;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class CommonConfig {
   public static final ModConfigSpec COMMON_SPEC;
   public static BooleanValue showWelcomeMessage;
   public static ConfigValue<List<? extends String>> rainfallImmuneEffects;
   public static ConfigValue<List<? extends String>> acidRainImmuneEffects;
   public static BooleanValue bossSpawnRequiresStoryProgression;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder COMMON_SPEC_BUILDER = new Builder();
      COMMON_SPEC_BUILDER.comment("Common Configs || This config file offer controls to many different things on the mod.")
         .comment("Changing something you don't know about, might break your game.")
         .push("common");
      showWelcomeMessage = COMMON_SPEC_BUILDER.comment("Show welcome message || Default: true").define("general.welcome_message", true);
      bossSpawnRequiresStoryProgression = COMMON_SPEC_BUILDER.comment(
            new String[]{
               "Whether certain bosses require story progression from the player (or a nearby player) before they can be fought.",
               "For example, to spawn Zaevorath one must have first killed the Nightwarden.",
               "Default: true"
            }
         )
         .define("boss.boss_spawn_requires_story_progression", true);
      rainfallImmuneEffects = COMMON_SPEC_BUILDER.comment(
            "List of effect IDs that are immune to Rainfall cleanse || Example: [\"minecraft:blindness\", \"minecraft:darkness\"]"
         )
         .defineList("effect.rainfall_immune_effects", Collections.emptyList(), obj -> obj instanceof String && !((String)obj).isEmpty());
      acidRainImmuneEffects = COMMON_SPEC_BUILDER.comment(
            "List of effect IDs that are immune to Acid Rain cleanse || Example: [\"minecraft:absorption\", \"minecraft:health_boost\"]"
         )
         .defineList("effect.acid_rain_immune_effects", Collections.emptyList(), obj -> obj instanceof String && !((String)obj).isEmpty());
      COMMON_SPEC_BUILDER.pop();
      COMMON_SPEC = COMMON_SPEC_BUILDER.build();
   }
}
