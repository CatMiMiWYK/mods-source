package com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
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

public class UndeadHydra {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter00000023 = new StatGetterEffectLevel(EffectGuiStats.undeadHydraEffect, 1.0);
      StatGetterEffectEfficiency statGetter00000024 = new StatGetterEffectEfficiency(EffectGuiStats.undeadHydraEffect, 1.0);
      IStatGetter[] statGetters00000033 = new IStatGetter[]{statGetter00000023, statGetter00000024};
      IStatFormat[] statFormats00000033 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar00000033 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.undead_hydra.name",
         0.0,
         25.0,
         false,
         false,
         false,
         statGetter00000023,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.undead_hydra.tooltip", statGetters00000033, statFormats00000033)
      );
      WorkbenchStatsGui.addBar(statBar00000033);
      HoloStatsGui.addBar(statBar00000033);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked() != null) {
         LivingEntity livingEntity = event.getAttacked();
         float effectLevel1 = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.undeadHydraEffect);
         float effectLevel2 = (float)MMTEffectHelper.getInstance().getAllEffectLevel(livingEntity, EffectGuiStats.undeadHydraEffect);
         float effectLevel3 = (float)MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(livingEntity, EffectGuiStats.undeadHydraEffect);
         int effectLevel = (int)Math.max(effectLevel3, Math.max(effectLevel1, effectLevel2));
         float effectEfficiency1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.undeadHydraEffect);
         float effectEfficiency2 = MMTEffectHelper.getInstance().getAllEffectEfficiency(livingEntity, EffectGuiStats.undeadHydraEffect);
         float effectEfficiency3 = MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(livingEntity, EffectGuiStats.undeadHydraEffect);
         int effectEfficiency = (int)Math.max(effectEfficiency3, Math.max(effectEfficiency1, effectEfficiency2));
         if (effectLevel > 0 && effectEfficiency > 0) {
            float hp = livingEntity.getHealth();
            float mhp = livingEntity.getMaxHealth();
            float finish = 100.0F * hp / mhp;
            if (finish > (float)(effectLevel * 3)) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, effectEfficiency * 20, 0));
            } else if (finish <= (float)(effectLevel * 3) && finish > (float)(effectLevel * 2)) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, effectEfficiency * 20, 1));
            } else if (finish <= (float)(effectLevel * 2) && finish > (float)effectLevel) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, effectEfficiency * 20, 2));
            } else if (finish <= (float)effectLevel) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, effectEfficiency * 20, 3));
            }
         }
      }
   }
}
