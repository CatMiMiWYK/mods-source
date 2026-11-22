package com.inolia_zaicek.more_mod_tetra.Effect.MMT.NitenIchiryu;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class NitenIchiryuWakizashi {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.NitenIchiryuWakizashiEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.niten_ichiryu_wakizashi.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.niten_ichiryu_wakizashi.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         ItemStack mainHandItem = player.getMainHandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.NitenIchiryuWakizashiEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel = (int)((float)effectLevel + mainEffectLevel);
            }
         }

         if (effectLevel > 0) {
            if (!player.hasEffect(MMTEffectsRegister.NitenIchiryuKatana)) {
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.NitenIchiryuWakizashi, 200, 0));
            } else {
               player.removeEffect(MMTEffectsRegister.NitenIchiryuWakizashi);
               player.removeEffect(MMTEffectsRegister.NitenIchiryuKatana);
               event.addNormalMulti((float)effectLevel / 100.0F);
            }
         }
      }
   }
}
