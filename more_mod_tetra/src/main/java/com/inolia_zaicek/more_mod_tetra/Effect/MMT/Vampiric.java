package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Vampiric {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.vampiricEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.vampiric.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.vampiric.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity player) {
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.vampiricEffect);
         float damage = event.getAmount();
         if (effectLevel > 0) {
            float number = (float)effectLevel / 100.0F;
            player.heal(damage * number);
         }
      } else if (event.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.vampiricEffect);
         float damage = event.getAmount();
         if (effectLevel > 0) {
            float number = (float)effectLevel / 100.0F;
            playerx.heal(damage * number);
         }
      }
   }
}
