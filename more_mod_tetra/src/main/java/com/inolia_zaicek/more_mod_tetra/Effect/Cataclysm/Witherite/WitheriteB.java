package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Witherite;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

public class WitheriteB {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("cataclysm") && event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity mob = event.getAttacked();
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.witheriteEffect);
         if (effectLevel > 0) {
            if (mob.hasEffect(MobEffects.WITHER)) {
               int buffLevel = mob.getEffect(MobEffects.WITHER).getAmplifier();
               int buffTime = mob.getEffect(MobEffects.WITHER).getDuration();
               map.put(
                  MobEffects.WITHER,
                  new MobEffectInstance(MobEffects.WITHER, Math.min(1200, Math.max(200, buffTime * 2)), Math.min(4, buffLevel + effectLevel))
               );
               event.addNormalMulti((float)effectLevel / 100.0F / (float)(6 - Math.min(5, buffLevel + 1)));
            } else {
               mob.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, effectLevel));
            }
         }
      }
   }
}
