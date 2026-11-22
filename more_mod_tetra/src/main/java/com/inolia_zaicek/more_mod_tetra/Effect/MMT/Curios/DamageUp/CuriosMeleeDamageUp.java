package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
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

public class CuriosMeleeDamageUp {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.curiosMeleeDamageUpEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_melee_damage_up.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_melee_damage_up.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("curios")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
            float effectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(player, EffectGuiStats.curiosMeleeDamageUpEffect);
            if (effectLevel > 0.0F && MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
               event.addIndependentMulti(1.0F + effectLevel / 100.0F);
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
            float effectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(playerx, EffectGuiStats.curiosMeleeDamageUpEffect);
            if (effectLevel > 0.0F && MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
               event.addIndependentMulti(1.0F + effectLevel / 100.0F);
            }
         }
      }
   }
}
