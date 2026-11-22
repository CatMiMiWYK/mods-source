package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.api.particle.JetFlamesParticleManager;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class AerialCollapseHelperEffect extends MobEffect {
   public AerialCollapseHelperEffect() {
      super(MobEffectCategory.BENEFICIAL, 0);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         if (duration > 60) {
            entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
            entity.addEffect(new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this), 60, amplifier, false, true));
         }

         if (duration == 5 && !entity.level().isClientSide) {
            CameraShakeManager.addCameraShake(new CameraShakeData(entity.level(), 20, entity.position(), 8.0F));
         }
      }

      if (!entity.level().isClientSide) {
         TOGeneralUtils.applyHovering(entity, 5.0, 0.06, 0.1, true);
         ParticleOptions[] particleTypes = new ParticleOptions[]{ParticleHelper.ACID, ParticleHelper.ACID_BUBBLE};
         int[] spawnPercentages = new int[]{10, 90};
         JetFlamesParticleManager.createJetFlamesBelowDefaulted(entity.level(), entity, particleTypes, spawnPercentages, 8, false);
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
