package com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.LightningDragonSteel;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class LightningDragonPower {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.lightningDragonPowerEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.lightning_dragon_power.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.lightning_dragon_power.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("iceandfire")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.lightningDragonPowerEffect);
            if (effectLevel > 0.0F && event.hurtEvent.getSource().is(DamageTypeTags.IS_LIGHTNING)) {
               float number = effectLevel / 100.0F;
               event.addNormalMulti(0.0F + number);
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntityx) {
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.lightningDragonPowerEffect);
            if (effectLevel > 0.0F && event.hurtEvent.getSource().is(DamageTypeTags.IS_LIGHTNING)) {
               float number = effectLevel / 100.0F;
               event.addNormalMulti(0.0F + number);
            }
         }

         if (event.getAttacked() != null) {
            LivingEntity livingEntityxx = event.getAttacked();
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityxx, EffectGuiStats.lightningDragonPowerEffect);
            if (effectLevel > 0.0F && event.hurtEvent.getSource() == livingEntityxx.damageSources().lightningBolt()) {
               event.setResult(Result.DENY);
            }
         }
      }
   }
}
