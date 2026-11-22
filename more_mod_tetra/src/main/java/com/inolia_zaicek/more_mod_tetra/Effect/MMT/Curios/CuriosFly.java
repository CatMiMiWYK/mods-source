package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class CuriosFly {
   private static final int MAX_FLY_TICKS = 200;
   private static final double FLY_SPEED = 0.05;
   public static final int RECHARGE_RATE_TICKS_PER_TICK = 5;

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter1 = new StatGetterEffectLevel(EffectGuiStats.curiosFlyEffect, 1.0);
      StatGetterEffectEfficiency statGetter2 = new StatGetterEffectEfficiency(EffectGuiStats.curiosFlyEffect, 1.0);
      IStatGetter[] statGetters = new IStatGetter[]{statGetter1, statGetter2};
      IStatFormat[] statFormats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_fly.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter1,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.curios_fly.tooltip", statGetters, statFormats)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }
}
