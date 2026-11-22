package com.gametechbc.traveloptics.api.particle;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.Random;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class CylinderParticleManager {
   private static final Random RANDOM = new Random();

   public static void spawnParticles(
      Level level, Entity entity, int particleCount, ParticleOptions particleType, ParticleDirection direction, double radius, double height, double yOffset
   ) {
      if (!level.isClientSide) {
         double baseY = entity.getY() + yOffset;

         for (int i = 0; i < particleCount; i++) {
            double theta = (Math.PI * 2) * RANDOM.nextDouble();
            double yPosition = baseY + RANDOM.nextDouble() * height;
            double xOffset = radius * Math.cos(theta);
            double zOffset = radius * Math.sin(theta);
            Vec3 directionVector;
            if (direction == ParticleDirection.UPWARD) {
               directionVector = new Vec3(0.0, 1.0, 0.0).normalize();
            } else if (direction == ParticleDirection.DOWNWARD) {
               directionVector = new Vec3(0.0, -1.0, 0.0).normalize();
            } else if (direction == ParticleDirection.INWARD) {
               directionVector = new Vec3(-xOffset, 0.0, -zOffset).normalize();
            } else {
               directionVector = new Vec3(xOffset, 0.0, zOffset).normalize();
            }

            MagicManager.spawnParticles(
               level,
               particleType,
               entity.getX() + xOffset,
               yPosition,
               entity.getZ() + zOffset,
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
