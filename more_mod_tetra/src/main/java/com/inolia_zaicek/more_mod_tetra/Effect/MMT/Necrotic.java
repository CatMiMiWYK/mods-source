package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Necrotic {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.necroticEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.necrotic.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.necrotic.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getEntity();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.necroticEffect);
         float hp = player.getHealth();
         if (effectLevel > 0) {
            float number = (float)effectLevel / 100.0F;
            player.heal(1.0F + event.getAmount() * number);
            if (hp > 1.0F) {
               player.invulnerableTime = 0;
               if (player instanceof Player player1) {
                  mob.setLastHurtByPlayer(player1);
               }

               player.hurt(player.damageSources().magic(), Math.max(1.0F, hp * number));
               if (player instanceof Player player1) {
                  mob.setLastHurtByPlayer(player1);
               }
            } else {
               player.heal(1.0F);
               player.invulnerableTime = 0;
               if (player instanceof Player player1) {
                  mob.setLastHurtByPlayer(player1);
               }

               player.hurt(player.damageSources().magic(), Math.max(1.0F, hp * number));
               if (player instanceof Player player1) {
                  mob.setLastHurtByPlayer(player1);
               }
            }
         }
      }
   }
}
