package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public class Poison {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.poisonEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.poison.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.poison.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.poisonEffect);
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         if (effectLevel > 0) {
            mob.addEffect(new MobEffectInstance(MobEffects.POISON, 200, effectLevel - 1));
            if (!mob.hasEffect(MobEffects.POISON)) {
               map.put(MobEffects.POISON, new MobEffectInstance(MobEffects.POISON, 200, effectLevel - 1));
            }
         }

         int effectLevel1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.attack_glowing_buff_Effect);
         if (effectLevel1 > 0) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * effectLevel1, 0));
            if (!mob.hasEffect(MobEffects.GLOWING)) {
               map.put(MobEffects.GLOWING, new MobEffectInstance(MobEffects.GLOWING, 20 * effectLevel1, 0));
            }
         }
      }

      if (ModList.get().isLoaded("immortalers_delight")
         && event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity
         && event.getAttacked() != null) {
         float effectLevelx = (float)(
            MMTCuriosHelper.getInstance().getCuriosEffectLevel(livingEntity, EffectGuiStats.immortalers_delight_gas_poison_Effect)
               + MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.immortalers_delight_gas_poison_Effect)
         );
         if (effectLevelx > 0.0F && event.getAttacked() != null) {
            LivingEntity mobx = event.getAttacked();
            mobx.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "gas_poison")).orElseThrow(),
                  200,
                  (int)(effectLevelx - 1.0F)
               )
            );
            if (!EntityType.getKey(mobx.getType()).toString().equals("eeeabsmobs:immortal")
               && !mobx.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "gas_poison")).orElseThrow()
               )) {
               Map<Holder<MobEffect>, MobEffectInstance> mapx = mobx.getActiveEffectsMap();
               mapx.put(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "gas_poison")).orElseThrow(),
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "gas_poison")).orElseThrow(),
                     200,
                     (int)(effectLevelx - 1.0F)
                  )
               );
            }
         }
      }
   }
}
