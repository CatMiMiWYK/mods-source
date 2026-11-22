package com.gametechbc.traveloptics.api.particle;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.Random;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class SphereParticleManager {
   private static final Random RANDOM = new Random();

   public static void spawnParticles(Level level, Entity entity, int particleCount, ParticleOptions particleType, ParticleDirection direction, double parameter) {
      if (!level.isClientSide) {
         double centerY = entity.getY() + (double)entity.getBbHeight() * 0.5;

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
               Vec3 directionVector = new Vec3(
                     entity.getX() - (entity.getX() + xOffset), centerY - (centerY + yOffset), entity.getZ() - (entity.getZ() + zOffset)
                  )
                  .normalize();
               MagicManager.spawnParticles(
                  level,
                  particleType,
                  entity.getX() + xOffset,
                  centerY + yOffset,
                  entity.getZ() + zOffset,
                  0,
                  directionVector.x,
                  directionVector.y,
                  directionVector.z,
                  0.1,
                  true
               );
            } else {
               Vec3 directionVector = new Vec3(xOffset, yOffset, zOffset).normalize().scale(parameter);
               MagicManager.spawnParticles(
                  level,
                  particleType,
                  entity.getX(),
                  centerY,
                  entity.getZ(),
                  0,
                  directionVector.x,
                  directionVector.y,
                  directionVector.z,
                  0.1,
                  true
               );
            }
         }
      }
   }
}
