package com.gametechbc.traveloptics.api.particle;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class OrbitingParticleManager {
   public static void spawnOrbitingParticle(
      Entity entity,
      ParticleOptions particle,
      float rotationSpeed,
      double radius,
      double yOffset,
      OrbitingParticleManager.OrbitDirection direction,
      boolean force,
      boolean magicManagerMode
   ) {
      Level level = entity.level();
      float time = (float)(level.getGameTime() % 360L);
      float angle = time * rotationSpeed * (float) (Math.PI / 180.0);
      if (direction == OrbitingParticleManager.OrbitDirection.COUNTERCLOCKWISE) {
         angle = -angle;
      }

      double offsetX = Math.cos((double)angle) * radius;
      double offsetZ = Math.sin((double)angle) * radius;
      double posY = entity.getY() + yOffset;
      double x = entity.getX() + offsetX;
      double z = entity.getZ() + offsetZ;
      if (magicManagerMode) {
         MagicManager.spawnParticles(level, particle, x, posY, z, 0, 0.0, 0.0, 0.0, 0.05, force);
      } else {
         level.addParticle(particle, force, x, posY, z, 0.0, 0.0, 0.0);
      }
   }

   public static enum OrbitDirection {
      CLOCKWISE,
      COUNTERCLOCKWISE;
   }
}
