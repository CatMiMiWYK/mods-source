package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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

public class BokushuuSDesire {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.bokushuuSDesireEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.bokushuu_s_desire.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.bokushuu_s_desire.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         float effectLevel = (float)Math.max(
            MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.bokushuuSDesireEffect),
            MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.bokushuuSDesireEffect)
         );
         if (effectLevel > 0.0F) {
            if (player.hasEffect(MMTEffectsRegister.BokushuuSDesire)) {
               int time = player.getEffect(MMTEffectsRegister.BokushuuSDesire).getDuration();
               float number1 = effectLevel / 100.0F;
               float number2 = (float)time / 100.0F;
               float finish = number1 * number2;
               event.addNormalMulti(finish);
            }

            player.addEffect(new MobEffectInstance(MMTEffectsRegister.BokushuuSDesire, 100, 0));
         }
      }
   }
}
