package com.gametechbc.traveloptics.effects.lingering_strain;

import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics"
)
public class LingeringStrainHandler {
   @SubscribeEvent
   public static void onLivingDamage(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && player.hasEffect(TravelopticsEffects.LINGERING_STRAIN)) {
         boolean intercept = !event.getSource().is(TravelopticsDamageTypes.LINGERING_STRAIN) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY);
         if (intercept) {
            event.setCanceled(true);
            TOCapabilityHelper.addLingeringStrain(player, event.getAmount());
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && TOCapabilityHelper.hasLingeringStrain(player)) {
         TOCapabilityHelper.clearLingeringStrain(player);
      }
   }

   public static void tickPendingStrain(ServerPlayer player) {
      float instalment = TOCapabilityHelper.takeLingeringStrainInstalment(player);
      if (instalment > 0.0F) {
         DamageSource source = new DamageSource(DamageSources.getHolderFromResource(player, TravelopticsDamageTypes.LINGERING_STRAIN), player, null);
         DamageSources.ignoreNextKnockback(player);
         player.hurt(source, instalment);
         player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 1.0F);
      }
   }
}
