package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

public class AbyssalFinish {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.abyssalFinishEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.abyssal_finish.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.abyssal_finish.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
            LivingEntity mob = event.getAttacked();
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.abyssalFinishEffect);
            if (effectLevel > 0.0F && mob.hasEffect(ModEffect.EFFECTABYSSAL_CURSE)) {
               int buffLevel = mob.getEffect(ModEffect.EFFECTABYSSAL_CURSE).getAmplifier();
               if (buffLevel >= 4) {
                  float buffTime = (float)mob.getEffect(ModEffect.EFFECTABYSSAL_CURSE).getDuration() / 20.0F;
                  mob.invulnerableTime = 0;
                  if (livingEntity instanceof Player player) {
                     mob.setLastHurtByPlayer(player);
                  }

                  mob.hurt(mob.damageSources().magic(), buffTime * 1.6F);
                  if (livingEntity instanceof Player player) {
                     mob.setLastHurtByPlayer(player);
                  }

                  map.remove(ModEffect.EFFECTABYSSAL_CURSE);
               }
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntityx) {
            LivingEntity mob = event.getAttacked();
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.abyssalFinishEffect);
            if (effectLevel > 0.0F && mob.hasEffect(ModEffect.EFFECTABYSSAL_CURSE)) {
               int buffLevel = mob.getEffect(ModEffect.EFFECTABYSSAL_CURSE).getAmplifier();
               if (buffLevel >= 4) {
                  float buffTimex = (float)mob.getEffect(ModEffect.EFFECTABYSSAL_CURSE).getDuration() / 20.0F;
                  mob.invulnerableTime = 0;
                  if (livingEntityx instanceof Player player) {
                     mob.setLastHurtByPlayer(player);
                  }

                  mob.hurt(mob.damageSources().magic(), buffTimex * 1.6F);
                  if (livingEntityx instanceof Player player) {
                     mob.setLastHurtByPlayer(player);
                  }

                  map.remove(ModEffect.EFFECTABYSSAL_CURSE);
               }
            }
         }
      }
   }
}
