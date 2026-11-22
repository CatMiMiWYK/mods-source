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

public class BlessingsOfWater {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.blessingsOfWaterEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.blessings_of_water.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.blessings_of_water.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked() != null) {
         LivingEntity player = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(player, EffectGuiStats.blessingsOfWaterEffect);
         if (effectLevel > 0.0F && (player.isInWaterOrRain() || player.isInWater() || player.isUnderWater())) {
            event.addNormalMulti(-effectLevel / 100.0F);
         }
      }

      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(player, EffectGuiStats.blessingsOfWaterEffect);
         if (effectLevel > 0.0F && (player.isInWaterOrRain() || player.isInWater() || player.isUnderWater())) {
            event.addNormalMulti(effectLevel / 100.0F);
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(playerx, EffectGuiStats.blessingsOfWaterEffect);
         if (effectLevel > 0.0F && (playerx.isInWaterOrRain() || playerx.isInWater() || playerx.isUnderWater())) {
            event.addNormalMulti(effectLevel / 100.0F);
         }
      }
   }
}
