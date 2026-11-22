package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import java.util.Map;
import java.util.Random;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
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

public class SirenicSerenade {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.sirenicSerenadeEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.sirenic_serenade.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.sirenic_serenade.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         float effectLevel = 0.0F;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.sirenicSerenadeEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel += mainEffectLevel;
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.sirenicSerenadeEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += offEffectLevel;
            }
         }

         if (effectLevel > 0.0F) {
            Random random = new Random();
            int debuffNumber = 0;
            if (random.nextInt(70) < 10) {
               mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
               if (!mob.hasEffect(MobEffects.WEAKNESS) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.WEAKNESS, new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
               }
            } else if (random.nextInt(70) < 20 && random.nextInt(70) >= 10) {
               mob.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
               if (!mob.hasEffect(MobEffects.POISON) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.POISON, new MobEffectInstance(MobEffects.POISON, 200, 0));
               }
            } else if (random.nextInt(70) < 30 && random.nextInt(70) >= 20) {
               if (mob.getRemainingFireTicks() <= 0) {
                  mob.setRemainingFireTicks(mob.getRemainingFireTicks() + 200);
               }
            } else if (random.nextInt(70) < 40 && random.nextInt(70) >= 30) {
               mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
               if (!mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.MOVEMENT_SLOWDOWN, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
               }
            } else if (random.nextInt(70) < 50 && random.nextInt(70) >= 40) {
               mob.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 0));
               if (!mob.hasEffect(MobEffects.WITHER) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.WITHER, new MobEffectInstance(MobEffects.WITHER, 200, 0));
               }
            } else if (random.nextInt(70) < 60 && random.nextInt(70) >= 50) {
               mob.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
               if (!mob.hasEffect(MobEffects.DARKNESS) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.DARKNESS, new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
               }
            } else if (random.nextInt(70) >= 60) {
               mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0));
               if (!mob.hasEffect(MobEffects.BLINDNESS) && !EntityType.getKey(mob.getType()).toString().equals("eeeabsmobs:immortal")) {
                  map.put(MobEffects.BLINDNESS, new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
               }
            }

            if (mob.hasEffect(MobEffects.WEAKNESS)) {
               debuffNumber++;
            }

            if (mob.hasEffect(MobEffects.POISON)) {
               debuffNumber++;
            }

            if (mob.getRemainingFireTicks() > 0) {
               debuffNumber++;
            }

            if (mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
               debuffNumber++;
            }

            if (mob.hasEffect(MobEffects.WITHER)) {
               debuffNumber++;
            }

            if (mob.hasEffect(MobEffects.DARKNESS)) {
               debuffNumber++;
            }

            if (mob.hasEffect(MobEffects.BLINDNESS)) {
               debuffNumber++;
            }

            if (debuffNumber > 0) {
               event.addNormalMulti(effectLevel / 100.0F * (float)debuffNumber);
            }
         }
      }
   }
}
