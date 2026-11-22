package com.inolia_zaicek.more_mod_tetra.config;
import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class MMTConfig {
   public static final Builder BUILDER = new Builder();
   public static final ConfigValue<Boolean> buff = BUILDER.comment("如果关闭了这个选项，那么纯白容器/御守的的词条检索将会仅限于这两个饰品——在非魔改环境下不需要开启，可以降低占用").define("buff", false);
   public static final ModConfigSpec SPEC;

   static {
      BUILDER.push("base");
      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
