package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class BanHealEvent {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void heal(LivingHealEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(MMTEffectsRegister.BanHeal)) {
         int buffLevel = entity.getEffect(MMTEffectsRegister.BanHeal).getAmplifier();
         if (buffLevel >= 4) {
            event.setAmount(0.0F);
         } else {
            float number = 1.0F - (float)buffLevel * 20.0F / 100.0F;
            float heal = event.getAmount();
            event.setAmount(heal * number);
         }
      }
   }
}
