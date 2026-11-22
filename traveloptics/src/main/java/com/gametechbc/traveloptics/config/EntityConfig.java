package com.gametechbc.traveloptics.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.io.File;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public class EntityConfig {
   public static final ModConfigSpec ENTITY_SPEC;
   public static DoubleValue nightwardenMaxDamageCeiling;
   public static DoubleValue cloneSlashesMultiplierFromBase;
   public static DoubleValue cloneSlashesHpDamage;
   public static DoubleValue dimensionalSpikeDamageMultiplierFromBase;
   public static DoubleValue spinCloneDamageMultiplierFromBase;
   public static DoubleValue spinClonesHpDamage;
   public static DoubleValue dropCloneDamageMultiplierFromBase;
   public static DoubleValue dropClonesHpDamage;
   public static DoubleValue endEruptionDamageMultiplierFromBase;
   public static DoubleValue explodeSpinCloneTrailDamageMultiplierFromBase;
   public static DoubleValue explodeSpinCloneTrailHpDamage;
   public static DoubleValue dragonSpiritHpDamage;

   public static void loadConfig(ModConfigSpec config, String path) {
   }

   static {
      Builder ENTITY_SPEC_BUILDER = new Builder();
      ENTITY_SPEC_BUILDER.comment("This config houses entity related extra config")
         .comment("If you want to change attributes like attack or hp. Use In-Control mod")
         .push("entity");
      nightwardenMaxDamageCeiling = ENTITY_SPEC_BUILDER.comment("Max damage can be dealt to Nightwarden in a single instance || Default 20.0")
         .defineInRange("nightwarden.nightwardenMaxDamageCeiling", 20.0, 10.0, 1000.0);
      cloneSlashesMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.5556")
         .defineInRange("nightwarden.cloneSlashesMultiplierFromBase", 0.5556, 0.1, 3.0);
      cloneSlashesHpDamage = ENTITY_SPEC_BUILDER.comment("Default 0.05").defineInRange("nightwarden.cloneSlashesHpDamage", 0.05, 0.0, 3.0);
      dimensionalSpikeDamageMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.6667")
         .defineInRange("nightwarden.dimensionalSpikeDamageMultiplierFromBase", 0.6667, 0.1, 3.0);
      spinCloneDamageMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.4444")
         .defineInRange("nightwarden.spinCloneDamageMultiplierFromBase", 0.4444, 0.1, 3.0);
      spinClonesHpDamage = ENTITY_SPEC_BUILDER.comment("Default 0.03").defineInRange("nightwarden.spinClonesHpDamage", 0.03, 0.0, 3.0);
      dropCloneDamageMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.4444")
         .defineInRange("nightwarden.dropClonesDamageMultiplierFromBase", 0.4444, 0.1, 3.0);
      dropClonesHpDamage = ENTITY_SPEC_BUILDER.comment("Default 0.05").defineInRange("nightwarden.dropClonesHpDamage", 0.05, 0.0, 3.0);
      endEruptionDamageMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.2778")
         .defineInRange("nightwarden.endEruptionDamageMultiplierFromBase", 0.2778, 0.1, 3.0);
      explodeSpinCloneTrailDamageMultiplierFromBase = ENTITY_SPEC_BUILDER.comment("Default 0.3611")
         .defineInRange("nightwarden.explodeSpinCloneTrailDamageMultiplierFromBase", 0.3611, 0.1, 3.0);
      explodeSpinCloneTrailHpDamage = ENTITY_SPEC_BUILDER.comment("Default 0.05").defineInRange("nightwarden.explodeSpinCloneTrailHpDamage", 0.05, 0.0, 3.0);
      dragonSpiritHpDamage = ENTITY_SPEC_BUILDER.comment("Default 0.1").defineInRange("nightwarden.dragonSpiritHpDamage", 0.1, 0.0, 3.0);
      ENTITY_SPEC_BUILDER.pop();
      ENTITY_SPEC = ENTITY_SPEC_BUILDER.build();
   }
}
