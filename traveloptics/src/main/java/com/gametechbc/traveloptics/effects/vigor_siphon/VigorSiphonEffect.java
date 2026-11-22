package com.gametechbc.traveloptics.effects.vigor_siphon;

import com.gametechbc.traveloptics.api.particle.ConnectedLineAnimatedParticle;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class VigorSiphonEffect extends MobEffect {
   public VigorSiphonEffect() {
      super(MobEffectCategory.BENEFICIAL, 10423267);
   }

   public static double getConnectionRange() {
      return 15.0;
   }

   public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
      Level level = livingEntity.level();
      if (!level.isClientSide) {
         AABB searchArea = livingEntity.getBoundingBox().inflate(getConnectionRange());
         List<LivingEntity> ownedSummons = level.getEntitiesOfClass(
            LivingEntity.class,
            searchArea,
            entity -> {
               if (entity instanceof IMagicSummon magicSummon
                  && entity.isAlive()
                  && magicSummon.getSummoner() != null
                  && magicSummon.getSummoner().getUUID().equals(livingEntity.getUUID())) {
                  return true;
               }

               return false;
            }
         );
         ownedSummons.stream()
            .min(Comparator.comparingDouble(livingEntity::distanceToSqr))
            .ifPresent(
               summon -> ConnectedLineAnimatedParticle.createParticleLineTo(
                     level,
                     livingEntity,
                     summon,
                     ConnectedLineAnimatedParticle.AnimationType.SPIRAL_HELIX,
                     livingEntity.tickCount,
                     true,
                     ConnectedLineAnimatedParticle.ParticleColor.BLOOD_RED,
                     ConnectedLineAnimatedParticle.ParticleColor.DARK_ORANGE
                  )
            );
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
