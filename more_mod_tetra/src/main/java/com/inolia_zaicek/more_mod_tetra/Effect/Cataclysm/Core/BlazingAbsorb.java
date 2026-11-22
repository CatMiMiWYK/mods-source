package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

public class BlazingAbsorb {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.blazingAbsorbEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.blazing_absorb.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.blazing_absorb.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
            LivingEntity mob = event.getAttacked();
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.blazingAbsorbEffect);
            if (effectLevel > 0.0F && mob.hasEffect(ModEffect.EFFECTBLAZING_BRAND)) {
               int buffLevel = mob.getEffect(ModEffect.EFFECTBLAZING_BRAND).getAmplifier();
               float mhp = (float)livingEntity.getAttributeValue(Attributes.MAX_HEALTH);
               float heal = mhp / 100.0F + 1.0F;
               livingEntity.heal(heal * (float)buffLevel);
               event.addNormalMulti(0.0F + effectLevel / 100.0F);
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntityx) {
            LivingEntity mob = event.getAttacked();
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.blazingAbsorbEffect);
            if (effectLevel > 0.0F && mob.hasEffect(ModEffect.EFFECTBLAZING_BRAND)) {
               int buffLevel = mob.getEffect(ModEffect.EFFECTBLAZING_BRAND).getAmplifier();
               float mhp = (float)livingEntityx.getAttributeValue(Attributes.MAX_HEALTH);
               float heal = mhp / 100.0F + 1.0F;
               livingEntityx.heal(heal * (float)buffLevel);
               event.addNormalMulti(0.0F + effectLevel / 100.0F);
            }
         }
      }
   }
}
