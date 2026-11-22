package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class PowerlessEvent {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(EffectLevelEvent event) {
      LivingEntity entity = event.getAttacker();
      if (entity.hasEffect(MMTEffectsRegister.Powerless)) {
         int buffLevel = entity.getEffect(MMTEffectsRegister.Powerless).getAmplifier();
         if (buffLevel >= 7) {
            event.setResult(Result.DENY);
         } else {
            event.addIndependentMulti((float)buffLevel * 15.0F / 100.0F);
         }
      }
   }
}
