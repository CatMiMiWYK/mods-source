package com.gametechbc.traveloptics.effects.flames_reborn;

import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.effect.MagicMobEffect;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public class FlamesRebornEffect extends MagicMobEffect {
   public FlamesRebornEffect() {
      super(MobEffectCategory.BENEFICIAL, 16729344);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.isDeadOrDying() && entity.level() instanceof ServerLevel serverLevel) {
         if (entity instanceof ServerPlayer player) {
            FlamesRebornHandler.RecordedPosition anchor = TOCapabilityHelper.getFlamesRebornAnchor(player);
            if (anchor != null && serverLevel.dimension().equals(anchor.dimension())) {
               MagicManager.spawnParticles(
                  serverLevel,
                  ParticleHelper.FIRE,
                  anchor.position().x,
                  anchor.position().y + 0.2,
                  anchor.position().z,
                  10,
                  0.2,
                  1.5,
                  0.2,
                  0.095,
                  false
               );
               int duration = player.getEffect(TravelopticsEffects.FLAMES_REBORN).getDuration();
               int pulseInterval;
               if (duration > 200) {
                  pulseInterval = 20;
               } else if (duration > 140) {
                  pulseInterval = 15;
               } else if (duration > 100) {
                  pulseInterval = 12;
               } else if (duration > 60) {
                  pulseInterval = 10;
               } else {
                  pulseInterval = 5;
               }

               if (duration % pulseInterval == 0) {
                  MagicManager.spawnParticles(
                     serverLevel,
                     new BlastwaveParticleOptions(new Vector3f(1.0F, 0.8F, 0.2F), 3.0F),
                     anchor.position().x,
                     anchor.position().y + 0.165F,
                     anchor.position().z,
                     1,
                     0.0,
                     0.0,
                     0.0,
                     0.0,
                     true
                  );
               }
            }
         }

         double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
         double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
         double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
         double velocityX = (entity.getRandom().nextDouble() - 0.5) * 0.2;
         double velocityY = (entity.getRandom().nextDouble() - 0.5) * 0.2;
         double velocityZ = (entity.getRandom().nextDouble() - 0.5) * 0.2;
         MagicManager.spawnParticles(
            serverLevel,
            ParticleHelper.FIRE,
            entity.getX() + offsetX,
            entity.getY() + offsetY,
            entity.getZ() + offsetZ,
            1,
            velocityX,
            velocityY,
            velocityZ,
            0.0,
            false
         );
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
