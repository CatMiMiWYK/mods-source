package com.gametechbc.traveloptics.api.particle;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class JetFlamesParticleManager {
   public static void createJetFlamesBelow(
      Level level,
      Entity entity,
      ParticleOptions[] particleOptions,
      int[] spawnPercentages,
      int totalParticles,
      double baseMotionY,
      double motionYVariation,
      boolean force
   ) {
      if (!level.isClientSide) {
         if (particleOptions.length != spawnPercentages.length) {
            throw new IllegalArgumentException("Particle options and spawn percentages arrays must have same length");
         }

         if (particleOptions.length < 1 || particleOptions.length > 3) {
            throw new IllegalArgumentException("Must have 1-3 particle types");
         }

         RandomSource random = level.getRandom();

         for (int i = 0; i < totalParticles; i++) {
            int randomValue = random.nextInt(100);
            ParticleOptions selectedParticle = null;
            int cumulativePercentage = 0;

            for (int j = 0; j < particleOptions.length; j++) {
               cumulativePercentage += spawnPercentages[j];
               if (randomValue < cumulativePercentage) {
                  selectedParticle = particleOptions[j];
                  break;
               }
            }

            if (selectedParticle != null) {
               double motionX = 0.0;
               double motionY = baseMotionY - random.nextDouble() * motionYVariation;
               double motionZ = 0.0;
               MagicManager.spawnParticles(
                  level, selectedParticle, entity.getX(), entity.getY(), entity.getZ(), 1, motionX, motionY, motionZ, 0.03, force
               );
            }
         }
      }
   }

   public static void createJetFlamesBelowDefaulted(
      Level level, Entity entity, ParticleOptions[] particleOptions, int[] spawnPercentages, int totalParticles, boolean force
   ) {
      createJetFlamesBelow(level, entity, particleOptions, spawnPercentages, totalParticles, -0.4, 0.2, force);
   }
}
