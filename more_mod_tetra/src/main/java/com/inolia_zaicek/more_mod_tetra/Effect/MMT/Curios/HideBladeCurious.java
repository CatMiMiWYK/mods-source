package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import net.minecraft.world.effect.MobEffect;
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

public class HideBladeCurious {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.hideBladeEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.hide_blade.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.hide_blade.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("curios") && event.hurtEvent.getSource().getEntity() instanceof Player player) {
         int effectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.hideBladeEffect);
         if (effectLevel > 0) {
            if (MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
               if (player.hasEffect(MMTEffectsRegister.HideBladeMax)) {
                  event.addNormalMulti(0.0F + (float)effectLevel / 100.0F);
                  player.removeEffect(MMTEffectsRegister.HideBlade);
                  player.removeEffect(MMTEffectsRegister.HideBladeMax);
               } else {
                  player.removeEffect(MMTEffectsRegister.HideBlade);
                  player.removeEffect(MMTEffectsRegister.HideBladeMax);
               }
            } else {
               player.removeEffect(MMTEffectsRegister.HideBlade);
               player.removeEffect(MMTEffectsRegister.HideBladeMax);
            }
         }
      }
   }
}
