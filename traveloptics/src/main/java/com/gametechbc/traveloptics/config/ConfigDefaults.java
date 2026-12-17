package com.gametechbc.traveloptics.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Registration-time values (item properties, armor materials, attribute containers) are created
 * during registry events. The configs used here are therefore registered as
 * {@code ModConfig.Type.STARTUP}, which NeoForge loads before registry events, so the loaded
 * user value can be read directly at construction time.
 */
public final class ConfigDefaults {
   private ConfigDefaults() {
   }

   public static <T> T get(ModConfigSpec spec, ModConfigSpec.ConfigValue<T> value) {
      return value.get();
   }
}
