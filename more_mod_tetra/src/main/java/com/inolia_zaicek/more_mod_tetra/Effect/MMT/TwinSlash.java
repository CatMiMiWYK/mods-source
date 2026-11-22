package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class TwinSlash {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.twinSlashEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.twin_slash.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.twin_slash.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      if (livingEntity.hasEffect(MMTEffectsRegister.StarBurstStream)
         && (
            !(livingEntity.getMainHandItem().getItem() instanceof ItemModularHandheld item1)
               || !(livingEntity.getOffhandItem().getItem() instanceof ItemModularHandheld item2)
               || item1.getEffectLevel(livingEntity.getMainHandItem(), EffectGuiStats.starBurstStreamEffect) <= 0
               || item2.getEffectLevel(livingEntity.getOffhandItem(), EffectGuiStats.starBurstStreamEffect) <= 0
         )) {
         livingEntity.removeEffect(MMTEffectsRegister.StarBurstStream);
      }

      if (livingEntity.hasEffect(MMTEffectsRegister.Eclipse)
         && (
            !(livingEntity.getMainHandItem().getItem() instanceof ItemModularHandheld item1)
               || !(livingEntity.getOffhandItem().getItem() instanceof ItemModularHandheld item2)
               || item1.getEffectLevel(livingEntity.getMainHandItem(), EffectGuiStats.eclipseEffect) <= 0
               || item2.getEffectLevel(livingEntity.getOffhandItem(), EffectGuiStats.eclipseEffect) <= 0
         )) {
         livingEntity.removeEffect(MMTEffectsRegister.Eclipse);
      }

      if (livingEntity.hasEffect(MMTEffectsRegister.EclipseStarBurstStream)
         && (
            !(livingEntity.getMainHandItem().getItem() instanceof ItemModularHandheld item1)
               || !(livingEntity.getOffhandItem().getItem() instanceof ItemModularHandheld item2)
               || item1.getEffectLevel(livingEntity.getMainHandItem(), EffectGuiStats.eclipseStarBurstStreamEffect) <= 0
               || item2.getEffectLevel(livingEntity.getOffhandItem(), EffectGuiStats.eclipseStarBurstStreamEffect) <= 0
         )) {
         livingEntity.removeEffect(MMTEffectsRegister.EclipseStarBurstStream);
      }
   }
}
