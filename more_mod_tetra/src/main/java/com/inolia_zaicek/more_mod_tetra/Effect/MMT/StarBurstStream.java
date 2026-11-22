package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import net.minecraft.world.InteractionHand;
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
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class StarBurstStream {
   public static final InteractionHand INTERACTION_HAND = InteractionHand.OFF_HAND;

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.starBurstStreamEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.star_burst_stream.name",
         0.0,
         18.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.star_burst_stream.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offHandItem = player.getOffhandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof ItemModularHandheld item && offHandItem.getItem() instanceof ItemModularHandheld item2) {
            int mainEffectLevel = item.getEffectLevel(mainHandItem, EffectGuiStats.starBurstStreamEffect);
            int offEffectLevel = item2.getEffectLevel(offHandItem, EffectGuiStats.starBurstStreamEffect);
            if (mainEffectLevel > 0 && offEffectLevel > 0 && MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
               if (!player.hasEffect(MMTEffectsRegister.StarBurstStream)) {
                  player.addEffect(new MobEffectInstance(MMTEffectsRegister.StarBurstStream, 150, 0));
               } else {
                  int buffLevel = player.getEffect(MMTEffectsRegister.StarBurstStream).getAmplifier();
                  player.addEffect(new MobEffectInstance(MMTEffectsRegister.StarBurstStream, 150, Math.min(17, buffLevel + 1)));
                  int time = Math.max(0, mob.invulnerableTime * (1 - buffLevel / 50));
                  mob.invulnerableTime = time;
               }
            }
         }
      }
   }
}
