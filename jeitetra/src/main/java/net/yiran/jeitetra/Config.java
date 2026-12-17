package net.yiran.jeitetra;

import java.util.Arrays;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class Config {
   private static final Builder BUILDER = new Builder();
   public static final ConfigValue<Boolean> JeiSubtypeScrollItem = BUILDER.define("JeiSubtypeScrollItem", true);
   public static final ConfigValue<Boolean> OutputReplacementItem = BUILDER.define("OutputReplacementItem", true);
   public static final ConfigValue<Boolean> ShowAllEffects = BUILDER.define("ShowAllEffects", true);
   public static final ConfigValue<Boolean> ShowAllMaterials = BUILDER.define("ShowAllMaterials", false);
   public static final ConfigValue<Boolean> ShowAllImprovements = BUILDER.define("ShowAllImprovements", false);
   public static final ConfigValue<Boolean> FilterEmptyReplacement = BUILDER.define("FilterEmptyReplacement", true);
   public static final ConfigValue<List<String>> JeiSubtypeModularItem = BUILDER.define(
      "JeiSubtypeModularItem",
      Arrays.asList(
         "tetra:modular_toolbelt",
         "tetra:modular_double",
         "tetra:modular_bow",
         "tetra:modular_crossbow",
         "tetra:modular_shield",
         "tetra:modular_single",
         "tetra:modular_sword"
      )
   );
   public static final ModConfigSpec SPEC = BUILDER.build();
}
