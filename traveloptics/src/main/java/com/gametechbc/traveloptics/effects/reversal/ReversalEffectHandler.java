package com.gametechbc.traveloptics.effects.reversal;

import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.ReversalOverlayPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class ReversalEffectHandler {
   @SubscribeEvent
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      if (event.getRayTraceResult() instanceof EntityHitResult result
         && result.getEntity() instanceof LivingEntity entity
         && entity.hasEffect(TravelopticsEffects.REVERSAL)) {
         Projectile projectile = event.getProjectile();
         event.setCanceled(true);
         MobEffectInstance effectInstance = entity.getEffect(TravelopticsEffects.REVERSAL);
         int amplifier = effectInstance != null ? effectInstance.getAmplifier() : 0;
         Vec3 lookDirection = entity.getLookAngle();
         projectile.setOwner(entity);
         double originalSpeed = projectile.getDeltaMovement().length();
         float newSpeed = (float)Math.max(originalSpeed * 1.5, 1.0);
         Vec3 newPos = entity.getEyePosition().add(lookDirection.scale(0.5));
         projectile.setPos(newPos.x, newPos.y, newPos.z);
         projectile.shoot(lookDirection.x, lookDirection.y, lookDirection.z, newSpeed, 0.0F);
         projectile.setDeltaMovement(lookDirection.scale((double)newSpeed));
         projectile.setYRot((float)(Math.atan2(lookDirection.x, lookDirection.z) * (180.0 / Math.PI)));
         projectile.setXRot(
            (float)(
               Math.atan2(lookDirection.y, Math.sqrt(lookDirection.x * lookDirection.x + lookDirection.z * lookDirection.z))
                  * (180.0 / Math.PI)
            )
         );
         projectile.hurtMarked = true;
         if (TravelopticsEffects.REVERSAL.get() instanceof ReversalEffect reversalEffect) {
            reversalEffect.triggerProjectileReflection(entity, projectile, amplifier);
         }

         entity.removeEffect(TravelopticsEffects.REVERSAL);
      }
   }

   @SubscribeEvent
   public static void onLivingHurtEvent(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(TravelopticsEffects.REVERSAL)) {
         if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
         }

         if (!(event.getSource().getDirectEntity() instanceof Projectile)) {
            float damage = event.getAmount();
            event.setCanceled(true);
            entity.setDeltaMovement(0.0, 0.0, 0.0);
            entity.hurtMarked = false;
            entity.setNoActionTime(10);
            MobEffectInstance effectInstance = entity.getEffect(TravelopticsEffects.REVERSAL);
            int amplifier = effectInstance != null ? effectInstance.getAmplifier() : 0;
            if (TravelopticsEffects.REVERSAL.get() instanceof ReversalEffect reversalEffect) {
               reversalEffect.triggerDamageReflection(entity, damage, amplifier);
            }

            entity.removeEffect(TravelopticsEffects.REVERSAL);
            return;
         }
      }

      if (entity.hasEffect(TravelopticsEffects.REVERSAL_INVULNERABILITY)) {
         if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLivingKnockBack(LivingKnockBackEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(TravelopticsEffects.REVERSAL) || entity.hasEffect(TravelopticsEffects.REVERSAL_INVULNERABILITY)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onEffectExpired(Expired event) {
      if (event.getEffectInstance() != null
         && event.getEffectInstance().getEffect() == TravelopticsEffects.REVERSAL.get()
         && event.getEntity() instanceof ServerPlayer serverPlayer) {
         int lostStacks = TOCapabilityHelper.getReversalComboStacks(serverPlayer);
         TOCapabilityHelper.clearReversalComboStacks(serverPlayer);
         TravelopticsMessages.sendToPlayer(new ReversalOverlayPacket(lostStacks), serverPlayer);
      }
   }
}
