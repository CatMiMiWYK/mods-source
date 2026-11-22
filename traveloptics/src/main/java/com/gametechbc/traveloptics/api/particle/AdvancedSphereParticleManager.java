package com.gametechbc.traveloptics.api.particle;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.Random;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class AdvancedSphereParticleManager {
   private static final Random RANDOM = new Random();

   public static void spawnParticles(
      Level level,
      double x,
      double y,
      double z,
      int particleCount,
      ParticleOptions particleType,
      ParticleDirection direction,
      double parameter,
      boolean alwaysVisible
   ) {
      if (!level.isClientSide) {
         double centerY = y;

         for (int i = 0; i < particleCount; i++) {
            double theta = (Math.PI * 2) * RANDOM.nextDouble();
            double phi = Math.acos(2.0 * RANDOM.nextDouble() - 1.0);
            double xOffset = Math.sin(phi) * Math.cos(theta);
            double yOffset = Math.sin(phi) * Math.sin(theta);
            double zOffset = Math.cos(phi);
            if (direction == ParticleDirection.INWARD) {
               xOffset *= parameter;
               yOffset *= parameter;
               zOffset *= parameter;
               Vec3 directionVector = new Vec3(x - (x + xOffset), centerY - (centerY + yOffset), z - (z + zOffset)).normalize();
               MagicManager.spawnParticles(
                  level,
                  particleType,
                  x + xOffset,
                  centerY + yOffset,
                  z + zOffset,
                  0,
                  directionVector.x,
                  directionVector.y,
                  directionVector.z,
                  0.1,
                  alwaysVisible
               );
            } else {
               Vec3 directionVector = new Vec3(xOffset, yOffset, zOffset).normalize().scale(parameter);
               MagicManager.spawnParticles(
                  level, particleType, x, centerY, z, 0, directionVector.x, directionVector.y, directionVector.z, 0.1, alwaysVisible
               );
            }
         }
      }
   }
}
