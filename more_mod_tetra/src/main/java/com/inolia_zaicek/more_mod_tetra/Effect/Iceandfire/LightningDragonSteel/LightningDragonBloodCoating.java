package com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.LightningDragonSteel;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.EntityType;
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

public class LightningDragonBloodCoating {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.lightningDragonBloodCoatingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.lightning_dragon_blood_coating.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.lightning_dragon_blood_coating.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("iceandfire") && event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity mob = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.lightningDragonBloodCoatingEffect);
         if (effectLevel > 0.0F) {
            float number = effectLevel / 100.0F;
            float numberA = effectLevel / 200.0F;
            if (EntityType.getKey(mob.getType()).toString().equals("iceandfire:fire_dragon")
               || EntityType.getKey(mob.getType()).toString().equals("iceandfire:ice_dragon")) {
               event.addNormalMulti(number);
            }

            if (EntityType.getKey(mob.getType()).toString().equals("iceandfire:lightning_dragon")) {
               event.addNormalMulti(numberA);
            }
         }
      }
   }
}
