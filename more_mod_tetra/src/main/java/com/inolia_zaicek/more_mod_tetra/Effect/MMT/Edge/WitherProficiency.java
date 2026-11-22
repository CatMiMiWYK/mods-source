package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class WitherProficiency {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.witherProficiencyEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.wither_proficiency.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.wither_proficiency.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getDirectEntity() instanceof LivingEntity player) {
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.witherProficiencyEffect);
         if (effectLevel > 0.0F && event.getSource().is(DamageTypeTags.WITHER_IMMUNE_TO)) {
            float number = effectLevel / 100.0F;
            float damage = event.getAmount();
            event.setAmount(damage * (1.0F + number));
         }
      } else if (event.getSource().getEntity() instanceof LivingEntity playerx) {
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.witherProficiencyEffect);
         if (effectLevel > 0.0F && event.getSource().is(DamageTypeTags.WITHER_IMMUNE_TO)) {
            float number = effectLevel / 100.0F;
            float damage = event.getAmount();
            event.setAmount(damage * (1.0F + number));
         }
      }
   }
}
