package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Collection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class PiglinKiller {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.piglinKillerEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.piglin_killer.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.piglin_killer.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.piglinKillerEffect);
         if (effectLevel > 0 && (mob instanceof Piglin || mob instanceof ZombifiedPiglin || mob instanceof PiglinBrute)) {
            event.addFixedDamage((float)effectLevel);
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.piglinKillerEffect);
         if (effectLevel > 0 && (mob instanceof Piglin || mob instanceof ZombifiedPiglin || mob instanceof PiglinBrute)) {
            event.addFixedDamage((float)effectLevel);
         }
      }
   }

   @SubscribeEvent
   public static void drop(LivingDropsEvent event) {
      if (event.getEntity() != null && event.getSource().getEntity() instanceof LivingEntity attacker) {
         Entity mob = event.getEntity();
         Collection<ItemEntity> drops = event.getDrops();
         if (mob instanceof Player) {
            return;
         }

         Level level = attacker.level();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.piglinKillerEffect);
         if (effectLevel > 0 && (mob instanceof Piglin || mob instanceof ZombifiedPiglin || mob instanceof PiglinBrute)) {
            for (int i = 0; i < effectLevel; i++) {
               ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.GOLD_NUGGET.getDefaultInstance());
               drops.add(itementity);
            }
         }
      }
   }
}
