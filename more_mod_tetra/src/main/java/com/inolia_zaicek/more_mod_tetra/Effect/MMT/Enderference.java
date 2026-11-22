package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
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
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Enderference {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.enderferenceEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.enderference.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.enderference.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity entity = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.enderferenceEffect);
         if (effectLevel > 0) {
            entity.addEffect(new MobEffectInstance(MMTEffectsRegister.Enderference, 200, 0));
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         LivingEntity entity = event.getAttacked();
         ItemStack mainHandItem = playerx.getMainHandItem();
         ItemStack offhandItem = playerx.getOffhandItem();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.enderferenceEffect);
         if (effectLevel > 0) {
            entity.addEffect(new MobEffectInstance(MMTEffectsRegister.Enderference, 200, 0));
         }
      }
   }
}
