package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import java.util.Random;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class CataclysmStun {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.cataclysmStunEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.cataclysm_stun.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.cataclysm_stun.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingDamageEvent.Pre event) {
      if (ModList.get().isLoaded("cataclysm")) {
         LivingEntity attacked = (LivingEntity) event.getEntity();
         Map<Holder<MobEffect>, MobEffectInstance> map = attacked.getActiveEffectsMap();
         if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.cataclysmStunEffect);
            if (effectLevel > 0) {
               Random random = new Random();
               if (effectLevel > 99) {
                  attacked.addEffect(new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(ModEffect.EFFECTSTUN, new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(MMTEffectsRegister.Unstun, new MobEffectInstance(MMTEffectsRegister.Unstun, 200, 0));
               } else if (random.nextInt(100) <= effectLevel) {
                  attacked.addEffect(new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(ModEffect.EFFECTSTUN, new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(MMTEffectsRegister.Unstun, new MobEffectInstance(MMTEffectsRegister.Unstun, 200, 0));
               }

               if (attacked.hasEffect(MMTEffectsRegister.Unstun)
                  && attacked.hasEffect(ModEffect.EFFECTSTUN)
                  && effectLevel <= 99
                  && random.nextInt(100) <= 100 - effectLevel) {
                  attacked.removeEffect(ModEffect.EFFECTSTUN);
                  attacked.removeEffect(MMTEffectsRegister.Unstun);
               }
            } else if (attacked.hasEffect(MMTEffectsRegister.Unstun) && attacked.hasEffect(ModEffect.EFFECTSTUN)) {
               attacked.removeEffect(ModEffect.EFFECTSTUN);
               attacked.removeEffect(MMTEffectsRegister.Unstun);
            }
         } else if (event.getSource().getDirectEntity() instanceof LivingEntity attackerx) {
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attackerx, EffectGuiStats.cataclysmStunEffect);
            if (effectLevel > 0) {
               Random randomx = new Random();
               if (effectLevel > 99) {
                  attacked.addEffect(new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(ModEffect.EFFECTSTUN, new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(MMTEffectsRegister.Unstun, new MobEffectInstance(MMTEffectsRegister.Unstun, 200, 0));
               } else if (randomx.nextInt(100) <= effectLevel) {
                  attacked.addEffect(new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(ModEffect.EFFECTSTUN, new MobEffectInstance(ModEffect.EFFECTSTUN, 200, 0));
                  map.put(MMTEffectsRegister.Unstun, new MobEffectInstance(MMTEffectsRegister.Unstun, 200, 0));
               }

               if (attacked.hasEffect(MMTEffectsRegister.Unstun)
                  && attacked.hasEffect(ModEffect.EFFECTSTUN)
                  && effectLevel <= 99
                  && randomx.nextInt(100) <= 100 - effectLevel) {
                  attacked.removeEffect(ModEffect.EFFECTSTUN);
                  attacked.removeEffect(MMTEffectsRegister.Unstun);
               }
            } else if (attacked.hasEffect(MMTEffectsRegister.Unstun) && attacked.hasEffect(ModEffect.EFFECTSTUN)) {
               attacked.removeEffect(ModEffect.EFFECTSTUN);
               attacked.removeEffect(MMTEffectsRegister.Unstun);
            }
         }
      }
   }
}
