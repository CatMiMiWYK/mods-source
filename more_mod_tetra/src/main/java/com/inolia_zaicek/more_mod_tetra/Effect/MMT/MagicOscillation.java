package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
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

public class MagicOscillation {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.magicOscillationEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.magic_oscillation.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.magic_oscillation.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getEntity();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.magicOscillationEffect);
         if (effectLevel > 0) {
            List<Mob> mobList = MMTUtil.mobList(4.0, mob);
            float number = (float)effectLevel / 100.0F;

            for (Mob mobs : mobList) {
               if (mobs != null) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  mobs.invulnerableTime = 0;
                  if (player instanceof Player player1) {
                     mob.setLastHurtByPlayer(player1);
                  }

                  mobs.hurt(mobs.damageSources().magic(), event.getAmount() * number);
                  if (player instanceof Player player1) {
                     mob.setLastHurtByPlayer(player1);
                  }
               }
            }
         }
      }
   }
}
