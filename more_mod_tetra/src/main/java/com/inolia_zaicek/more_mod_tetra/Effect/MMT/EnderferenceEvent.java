package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.bus.api.SubscribeEvent;

public class EnderferenceEvent {
   @SubscribeEvent
   public static void event(EntityTeleportEvent event) {
      if (event.getEntity() instanceof LivingEntity livingEntity && livingEntity.hasEffect(MMTEffectsRegister.Enderference)) {
         event.setCanceled(true);
      }
   }
}
