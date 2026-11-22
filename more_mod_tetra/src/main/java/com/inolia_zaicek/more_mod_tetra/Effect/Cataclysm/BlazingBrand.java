package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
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

public class BlazingBrand {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.blazingBrandEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.blazing_brand.name",
         0.0,
         5.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.blazing_brand.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm")) {
         if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntity) {
            LivingEntity mob = event.getAttacked();
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.blazingBrandEffect);
            if (effectLevel > 0) {
               if (mob.hasEffect(ModEffect.EFFECTBLAZING_BRAND)) {
                  int buffLevel = mob.getEffect(ModEffect.EFFECTBLAZING_BRAND).getAmplifier();
                  mob.addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, Math.min(4, buffLevel + effectLevel)));
                  map.put(
                     ModEffect.EFFECTBLAZING_BRAND,
                     new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, Math.min(4, buffLevel + effectLevel))
                  );
               } else {
                  mob.addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, effectLevel - 1));
                  map.put(
                     ModEffect.EFFECTBLAZING_BRAND,
                     new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, effectLevel - 1)
                  );
               }
            }
         } else if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntityx) {
            LivingEntity mob = event.getAttacked();
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.blazingBrandEffect);
            if (effectLevel > 0) {
               if (mob.hasEffect(ModEffect.EFFECTBLAZING_BRAND)) {
                  int buffLevel = mob.getEffect(ModEffect.EFFECTBLAZING_BRAND).getAmplifier();
                  map.put(
                     ModEffect.EFFECTBLAZING_BRAND,
                     new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, Math.min(4, buffLevel + effectLevel))
                  );
               } else {
                  map.put(
                     ModEffect.EFFECTBLAZING_BRAND,
                     new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, effectLevel - 1)
                  );
               }
            }
         }
      }
   }
}
