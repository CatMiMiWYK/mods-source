package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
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
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class MinerLantern {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.minerLanternEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.miner_lantern.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.miner_lantern.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity player = (LivingEntity)event.getEntity();
      ItemStack mainHandItem = player.getMainHandItem();
      ItemStack offhandItem = player.getOffhandItem();
      int effectLevel = 0;
      if (mainHandItem.getItem() instanceof IModularItem item) {
         float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.minerLanternEffect);
         if (mainEffectLevel > 0.0F) {
            effectLevel += (int)mainEffectLevel;
         }
      }

      if (offhandItem.getItem() instanceof IModularItem itemx) {
         float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.minerLanternEffect);
         if (offEffectLevel > 0.0F) {
            effectLevel += (int)offEffectLevel;
         }
      }

      if (effectLevel > 0) {
         if (player.level().getGameTime() % 20L == 0L) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0, true, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, true, true));
         }

         if (effectLevel > 1) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, effectLevel - 1, true, true, true));
         }
      }
   }
}
