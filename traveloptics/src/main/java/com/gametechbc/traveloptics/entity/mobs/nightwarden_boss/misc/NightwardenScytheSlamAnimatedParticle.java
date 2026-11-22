package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class NightwardenScytheSlamAnimatedParticle {
   private static final double HEIGHT = 14.0;
   private static final double CURVE_INTENSITY = 3.2;
   private static final double Y_OFFSET = -1.5;
   private static final double FORWARD_OFFSET = 5.0;
   private static final double LEFT_OFFSET = 0.85;
   private static final double RIGHT_OFFSET = 0.0;
   private static final int PARTICLES_PER_FRAME = 8;
   private static final double VERTICAL_TILT = -45.0;
   private static final double HORIZONTAL_TILT = -5.0;

   public static void spawnScytheSwingParticles(LivingEntity entity, int currentTick, int startTick, int endTick) {
      if (!entity.level().isClientSide && currentTick >= startTick && currentTick <= endTick) {
         float progress = (float)(currentTick - startTick) / (float)(endTick - startTick);
         spawnParticlesAtProgress(entity, progress);
      }
   }

   public static void spawnScytheSwingParticlesReverse(LivingEntity entity, int currentTick, int startTick, int endTick) {
      if (!entity.level().isClientSide && currentTick <= startTick && currentTick >= endTick) {
         float progress = (float)(startTick - currentTick) / (float)(startTick - endTick);
         spawnParticlesAtProgress(entity, progress);
      }
   }

   private static void spawnParticlesAtProgress(LivingEntity entity, float progress) {
      float forwardYaw = entity.getYRot();
      float forwardRad = (float)Math.toRadians((double)forwardYaw);
      double forwardX = (double)(-Mth.sin(forwardRad));
      double forwardZ = (double)Mth.cos(forwardRad);
      double arcRightZ = -forwardX;
      double totalSideOffset = -0.85;
      Vec3 basePos = entity.position().add(forwardX * 5.0, -1.5, forwardZ * 5.0).add(forwardZ * totalSideOffset, 0.0, arcRightZ * totalSideOffset);

      for (int i = 0; i < 8; i++) {
         float particleProgress = Mth.clamp(progress + (float)i * 0.02F, 0.0F, 1.0F);
         Vec3 particlePos = calculateScytheArcPosition(basePos, particleProgress, forwardX, forwardZ, entity.getYRot());
         MagicManager.spawnParticles(
            entity.level(),
            (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
            particlePos.x,
            particlePos.y,
            particlePos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }
   }

   private static Vec3 calculateScytheArcPosition(Vec3 basePos, float progress, double rightX, double rightZ, float entityYaw) {
      double yProgress = 1.0 - (double)progress;
      double y = basePos.y + yProgress * 14.0;
      double curveOffset = Math.sin((double)progress * Math.PI) * 3.2;
      double x = basePos.x + rightX * curveOffset;
      double z = basePos.z + rightZ * curveOffset;
      Vec3 centerPos = new Vec3(basePos.x, basePos.y + 7.0, basePos.z);
      Vec3 relativePos = new Vec3(x - centerPos.x, y - centerPos.y, z - centerPos.z);
      Vec3 tiltedPos = applyTiltRotations(relativePos, entityYaw);
      return centerPos.add(tiltedPos);
   }

   private static Vec3 applyTiltRotations(Vec3 pos, float entityYaw) {
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      double verticalTiltRad = Math.toRadians(-45.0);
      double horizontalTiltRad = Math.toRadians(-5.0);
      double entityYawRad = Math.toRadians((double)entityYaw);
      if (verticalTiltRad != 0.0) {
         double perpX = Math.cos(entityYawRad);
         double perpZ = Math.sin(entityYawRad);
         double forwardComponent = x * -Math.sin(entityYawRad) + z * Math.cos(entityYawRad);
         double newY = y * Math.cos(verticalTiltRad) - forwardComponent * Math.sin(verticalTiltRad);
         double newForward = y * Math.sin(verticalTiltRad) + forwardComponent * Math.cos(verticalTiltRad);
         x = x - forwardComponent * -Math.sin(entityYawRad) + newForward * -Math.sin(entityYawRad);
         z = z - forwardComponent * Math.cos(entityYawRad) + newForward * Math.cos(entityYawRad);
         y = newY;
      }

      if (horizontalTiltRad != 0.0) {
         double sideComponent = x * Math.cos(entityYawRad) + z * Math.sin(entityYawRad);
         double newY = y * Math.cos(horizontalTiltRad) - sideComponent * Math.sin(horizontalTiltRad);
         double newSide = y * Math.sin(horizontalTiltRad) + sideComponent * Math.cos(horizontalTiltRad);
         x = x - sideComponent * Math.cos(entityYawRad) + newSide * Math.cos(entityYawRad);
         z = z - sideComponent * Math.sin(entityYawRad) + newSide * Math.sin(entityYawRad);
         y = newY;
      }

      return new Vec3(x, y, z);
   }
}
