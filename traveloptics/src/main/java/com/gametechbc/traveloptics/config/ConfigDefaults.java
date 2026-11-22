package com.gametechbc.traveloptics.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Registration-time values (item properties, armor materials, attribute containers) are created
 * before NeoForge loads COMMON configs in 1.21, so {@link ModConfigSpec.ConfigValue#get()} cannot be used there.
 * This helper reads the value's default from the built spec instead of the loaded file.
 */
public final class ConfigDefaults {
   private ConfigDefaults() {
   }

   @SuppressWarnings("unchecked")
   public static <T> T get(ModConfigSpec spec, ModConfigSpec.ConfigValue<T> value) {
      Object specValue = spec.getSpec().get(value.getPath());
      if (specValue instanceof ModConfigSpec.ValueSpec valueSpec) {
         return (T)valueSpec.getDefault();
      }

      return (T)specValue;
   }
}
