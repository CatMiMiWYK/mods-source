package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import java.util.Random;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class VoidCollapseEffect extends MobEffect {
   private static final Random RANDOM = new Random();

   public VoidCollapseEffect() {
      super(MobEffectCategory.HARMFUL, 0);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         if (duration > 60) {
            entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
            entity.addEffect(new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this), 60, amplifier, false, true));
         }

         if (duration > 20) {
            entity.setDeltaMovement(entity.getDeltaMovement().x, 0.3, entity.getDeltaMovement().z);
         } else if (duration <= 10) {
            entity.setDeltaMovement(entity.getDeltaMovement().x, -3.0, entity.getDeltaMovement().z);
            if (duration == 5) {
               float damageAmount = (float)(amplifier + 1);
               entity.hurt(entity.damageSources().magic(), damageAmount);
            }
         }

         if (!entity.level().isClientSide && entity.tickCount % 2 == 0) {
            for (int i = 0; i < 5; i++) {
               double offsetX = (RANDOM.nextDouble() - 0.5) * (double)entity.getBbWidth();
               double offsetY = RANDOM.nextDouble() * (double)entity.getBbHeight();
               double offsetZ = (RANDOM.nextDouble() - 0.5) * (double)entity.getBbWidth();
               ((ServerLevel)entity.level())
                  .sendParticles(
                     (SimpleParticleType)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
                     entity.getX() + offsetX,
                     entity.getY() + offsetY,
                     entity.getZ() + offsetZ,
                     1,
                     0.0,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
