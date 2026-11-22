package com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class DyingStarParticleManager {
   public static void spawnAOEWarningParticles(DyingStarEntity entity) {
      if (!entity.level().isClientSide) {
         if (entity.tickCount >= 10 && entity.tickCount < 214) {
            float radius = entity.getRadius();
            double centerX = entity.getX();
            double centerZ = entity.getZ();
            double groundY = findGroundLevel(entity.level(), centerX, entity.getY(), centerZ);
            float chargingProgress = (float)entity.tickCount / 190.0F;
            spawnChargingPhaseParticles(entity, centerX, groundY, centerZ, radius, chargingProgress);
         }
      }
   }

   private static double findGroundLevel(Level level, double x, double y, double z) {
      for (int i = 0; i < 50; i++) {
         double checkY = y - (double)i;
         if (!level.getBlockState(new BlockPos((int)x, (int)checkY, (int)z)).isAir()) {
            return checkY + 1.0;
         }
      }

      return y - 10.0;
   }

   private static void spawnChargingPhaseParticles(DyingStarEntity entity, double centerX, double groundY, double centerZ, float radius, float progress) {
      int circlePoints = 100;
      float visibility = 0.1F + progress * 0.4F;
      RandomSource random = RandomSource.create();
      if (entity.tickCount % 4 == 0) {
         for (int i = 0; i < circlePoints; i++) {
            if (!(random.nextFloat() > visibility)) {
               double angle = (Math.PI * 2) * (double)i / (double)circlePoints;
               double x = centerX + Math.cos(angle) * (double)radius;
               double z = centerZ + Math.sin(angle) * (double)radius;
               double y = findGroundLevel(entity.level(), x, groundY + 5.0, z) + 0.1;
               MagicManager.spawnParticles(
                  entity.level(), (ParticleOptions)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get(), x, y, z, 1, 0.0, 0.0, 0.0, 0.0, true
               );
            }
         }
      }

      if (entity.tickCount % 20 == 0) {
         spawnGentlePulse(entity, centerX, groundY, centerZ, radius * 0.3F);
      }
   }

   private static void spawnGentlePulse(DyingStarEntity entity, double centerX, double groundY, double centerZ, float pulseRadius) {
      int pulseParticles = 12;

      for (int i = 0; i < pulseParticles; i++) {
         double angle = (Math.PI * 2) * (double)i / (double)pulseParticles;
         double x = centerX + Math.cos(angle) * (double)pulseRadius;
         double z = centerZ + Math.sin(angle) * (double)pulseRadius;
         double y = findGroundLevel(entity.level(), x, groundY + 5.0, z) + 0.1;
         MagicManager.spawnParticles(
            entity.level(), (ParticleOptions)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get(), x, y, z, 1, 0.0, 0.0, 0.0, 0.0, true
         );
      }
   }
}
