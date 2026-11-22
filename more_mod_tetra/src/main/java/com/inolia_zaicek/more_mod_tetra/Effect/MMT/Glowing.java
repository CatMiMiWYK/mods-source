package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Glowing {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.glowingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.glowing.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.glowing.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.glowingEffect);
         if (effectLevel > 0) {
            map.put(MobEffects.GLOWING, new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            if (mob.hasEffect(MobEffects.GLOWING)) {
               event.addNormalMulti((float)effectLevel / 100.0F);
            }
         }
      } else if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity playerx) {
         LivingEntity mob = event.getAttacked();
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.glowingEffect);
         if (effectLevel > 0) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            map.put(MobEffects.GLOWING, new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            if (mob.hasEffect(MobEffects.GLOWING)) {
               event.addNormalMulti((float)effectLevel / 100.0F);
            }
         }
      }
   }
}
