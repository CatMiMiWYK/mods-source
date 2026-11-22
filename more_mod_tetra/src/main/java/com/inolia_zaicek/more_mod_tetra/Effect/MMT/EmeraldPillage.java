package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class EmeraldPillage {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.emeraldPillageEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.emerald_pillage.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.emerald_pillage.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.emeraldPillageEffect);
         if (effectLevel > 0
            && (mob instanceof Villager || mob instanceof Pillager || mob instanceof WanderingTrader || mob instanceof Evoker || mob instanceof Vindicator)) {
            Level level = mob.level();
            BlockPos pos = mob.getOnPos();

            for (int i = 0; i < effectLevel; i++) {
               double x = (double)pos.getX() + 0.5;
               double y = (double)pos.getY() + 1.0;
               double z = (double)pos.getZ() + 0.5;
               ItemEntity itemEntity = new ItemEntity(level, x, y, z, Items.EMERALD.getDefaultInstance());
               itemEntity.setDeltaMovement(
                  (level.random.nextDouble() - 0.5) * 0.0, 0.3 + level.random.nextDouble() * 0.005, (level.random.nextDouble() - 0.5) * 0.0
               );
               level.addFreshEntity(itemEntity);
            }
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.emeraldPillageEffect);
         if (effectLevel > 0
            && (mob instanceof Villager || mob instanceof Pillager || mob instanceof WanderingTrader || mob instanceof Evoker || mob instanceof Vindicator)) {
            Level level = mob.level();
            BlockPos pos = mob.getOnPos();

            for (int i = 0; i < effectLevel; i++) {
               double x = (double)pos.getX() + 0.5;
               double y = (double)pos.getY() + 1.0;
               double z = (double)pos.getZ() + 0.5;
               ItemEntity itemEntity = new ItemEntity(level, x, y, z, Items.EMERALD.getDefaultInstance());
               itemEntity.setDeltaMovement(
                  (level.random.nextDouble() - 0.5) * 0.0, 0.3 + level.random.nextDouble() * 0.005, (level.random.nextDouble() - 0.5) * 0.0
               );
               level.addFreshEntity(itemEntity);
            }
         }
      }
   }
}
