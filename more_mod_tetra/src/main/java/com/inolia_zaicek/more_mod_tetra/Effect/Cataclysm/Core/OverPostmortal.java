package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class OverPostmortal {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.overPostmortalEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.over_postmortal.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.over_postmortal.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.overPostmortalEffect);
            if (effectLevel > 0.0F && livingEntity.hasEffect(ModEffect.EFFECTGHOST_SICKNESS)) {
               int buffLevel = livingEntity.getEffect(ModEffect.EFFECTGHOST_SICKNESS).getAmplifier();
               int buffTime = livingEntity.getEffect(ModEffect.EFFECTGHOST_SICKNESS).getDuration();
               if (buffTime > 20) {
                  livingEntity.removeEffect(ModEffect.EFFECTGHOST_SICKNESS);
                  livingEntity.addEffect(new MobEffectInstance(ModEffect.EFFECTGHOST_SICKNESS, buffLevel, buffTime / 2));
               } else {
                  livingEntity.removeEffect(ModEffect.EFFECTGHOST_SICKNESS);
               }
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntityx) {
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.overPostmortalEffect);
            if (effectLevel > 0.0F && livingEntityx.hasEffect(ModEffect.EFFECTGHOST_SICKNESS)) {
               int buffLevel = livingEntityx.getEffect(ModEffect.EFFECTGHOST_SICKNESS).getAmplifier();
               int buffTime = livingEntityx.getEffect(ModEffect.EFFECTGHOST_SICKNESS).getDuration();
               if (buffTime > 20) {
                  livingEntityx.removeEffect(ModEffect.EFFECTGHOST_SICKNESS);
                  livingEntityx.addEffect(new MobEffectInstance(ModEffect.EFFECTGHOST_SICKNESS, buffLevel, buffTime / 2));
               } else {
                  livingEntityx.removeEffect(ModEffect.EFFECTGHOST_SICKNESS);
               }
            }
         }
      }
   }
}
