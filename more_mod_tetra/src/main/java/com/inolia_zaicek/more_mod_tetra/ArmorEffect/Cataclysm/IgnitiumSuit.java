package com.inolia_zaicek.more_mod_tetra.ArmorEffect.Cataclysm;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import net.neoforged.fml.ModList;

public class IgnitiumSuit {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm")) {
         LivingEntity livingEntity = event.getAttacked();
         int effectLevel1 = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.ignitium_suit_Effect);
         int effectLevel2 = (int)MMTEffectHelper.getInstance().getAllArmorSumEffectEfficiency(livingEntity, EffectGuiStats.ignitium_suit_Effect);
         if (effectLevel1 > 0 && event.hurtEvent.getSource().is(DamageTypeTags.IS_FIRE)) {
            if (effectLevel1 >= 100) {
               event.setResult(Result.DENY);
            } else {
               event.addNormalMulti(-((float)effectLevel1) / 100.0F);
            }
         }

         if (effectLevel2 > 0) {
            LivingEntity mob = event.getAttacker();
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            if (mob.hasEffect(ModEffect.EFFECTBLAZING_BRAND)) {
               int buffLevel = mob.getEffect(ModEffect.EFFECTBLAZING_BRAND).getAmplifier();
               mob.addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, Math.min(4, buffLevel + effectLevel2)));
               map.put(
                  ModEffect.EFFECTBLAZING_BRAND,
                  new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, Math.min(4, buffLevel + effectLevel2))
               );
            } else {
               mob.addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, effectLevel2 - 1));
               map.put(
                  ModEffect.EFFECTBLAZING_BRAND, new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, effectLevel2 - 1)
               );
            }
         }
      }
   }
}
