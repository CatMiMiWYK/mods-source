package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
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

public class ShootingSun {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.shootingSunEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.shooting_sun.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.shooting_sun.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.shootingSunEffect);
         if (effectLevel > 0) {
            float number = (float)(effectLevel / 1000);
            float fireTime = (float)mob.getRemainingFireTicks();
            float finish = Math.min(30.0F, fireTime / 20.0F) * number;
            if (fireTime > 0.0F) {
               mob.setRemainingFireTicks((int)(fireTime + 100.0F));
               event.addNormalMulti(0.0F + finish);
            } else {
               mob.setRemainingFireTicks(100);
               event.addNormalMulti(0.0F + number);
            }
         }
      } else if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity playerx) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.shootingSunEffect);
         if (effectLevel > 0) {
            float number = (float)effectLevel / 1000.0F;
            float fireTime = (float)mob.getRemainingFireTicks();
            float finish = Math.min(30.0F, fireTime / 20.0F) * number;
            if (fireTime > 0.0F) {
               mob.setRemainingFireTicks((int)(fireTime + 100.0F));
               event.addNormalMulti(0.0F + finish);
            } else {
               mob.setRemainingFireTicks(100);
               event.addNormalMulti(0.0F + number);
            }
         }
      }
   }
}
