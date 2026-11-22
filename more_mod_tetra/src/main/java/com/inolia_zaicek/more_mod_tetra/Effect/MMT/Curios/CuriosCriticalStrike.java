package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import java.util.Random;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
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

public class CuriosCriticalStrike {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter1 = new StatGetterEffectLevel(EffectGuiStats.curiosCriticalStrikeEffect, 1.0);
      StatGetterEffectEfficiency statGetter2 = new StatGetterEffectEfficiency(EffectGuiStats.curiosCriticalStrikeEffect, 1.0);
      IStatGetter[] statGetters = new IStatGetter[]{statGetter1, statGetter2};
      IStatFormat[] statFormats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_critical_strike.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter1,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.curios_critical_strike.tooltip", statGetters, statFormats)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("curios")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
            float chance = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(player, EffectGuiStats.curiosCriticalStrikeEffect);
            float damage = MMTCuriosHelper.getInstance().getCuriosEffectEfficiency(player, EffectGuiStats.curiosCriticalStrikeEffect);
            Random random = new Random();
            if (chance > 0.0F && (float)random.nextInt(100) <= chance) {
               event.addIndependentMulti(1.0F + damage / 100.0F);
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
            float chance = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(playerx, EffectGuiStats.curiosCriticalStrikeEffect);
            float damage = MMTCuriosHelper.getInstance().getCuriosEffectEfficiency(playerx, EffectGuiStats.curiosCriticalStrikeEffect);
            Random random = new Random();
            if (chance > 0.0F && (float)random.nextInt(100) <= chance) {
               event.addIndependentMulti(1.0F + damage / 100.0F);
            }
         }
      }
   }
}
