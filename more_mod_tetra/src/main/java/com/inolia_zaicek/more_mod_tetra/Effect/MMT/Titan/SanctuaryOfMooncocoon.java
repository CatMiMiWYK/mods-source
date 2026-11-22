package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class SanctuaryOfMooncocoon {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.sanctuaryOfMooncocoonEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.sanctuary_of_mooncocoon.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.sanctuary_of_mooncocoon.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked().hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoon)
         && !event.getAttacked().hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoonCooldown)) {
         event.setResult(Result.DENY);
      }

      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity
         && livingEntity.hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoon)) {
         livingEntity.removeEffect(MMTEffectsRegister.SanctuaryOfMooncocoon);
      }

      if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntity
         && livingEntity.hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoon)) {
         livingEntity.removeEffect(MMTEffectsRegister.SanctuaryOfMooncocoon);
      }
   }

   @SubscribeEvent
   public static void heal(LivingHealEvent event) {
      if (event.getEntity().hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoon)) {
         event.getEntity().removeEffect(MMTEffectsRegister.SanctuaryOfMooncocoon);
      }
   }
}
