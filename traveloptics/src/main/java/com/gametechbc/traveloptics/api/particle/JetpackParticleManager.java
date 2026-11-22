package com.gametechbc.traveloptics.api.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JetpackParticleManager {
   private static final double OFFSET_X = 0.45;
   private static final double OFFSET_Y = 1.35;
   private static final double OFFSET_Z = -0.58;
   private static final double FIRE_SPEED = -0.4;
   private static final double SPREAD = 0.15;
   private static final double SPEED_VARIATION = 0.05;

   public static void spawnParticles(Player player, ParticleOptions particleOptions, int particleCount, boolean useSendParticles) {
      Level level = player.level();
      Vec3 lookVec = player.getLookAngle();
      Vec3 horizontalLookVec = new Vec3(lookVec.x, 0.0, lookVec.z).normalize();
      Vec3 rightThruster = player.position()
         .add(
            -horizontalLookVec.z * 0.45 + horizontalLookVec.x * -0.58,
            1.35,
            horizontalLookVec.x * 0.45 + horizontalLookVec.z * -0.58
         );
      Vec3 leftThruster = player.position()
         .add(
            horizontalLookVec.z * 0.45 + horizontalLookVec.x * -0.58,
            1.35,
            -horizontalLookVec.x * 0.45 + horizontalLookVec.z * -0.58
         );

      for (int i = 0; i < particleCount; i++) {
         double spreadX = (Math.random() - 0.5) * 0.15;
         double spreadZ = (Math.random() - 0.5) * 0.15;
         double speedVariation = Math.random() * 0.05;
         Vec3 fireMotion = new Vec3(spreadX, -0.4 - speedVariation, spreadZ);
         if (useSendParticles) {
            if (level instanceof ServerLevel serverLevel) {
               serverLevel.sendParticles(
                  particleOptions,
                  rightThruster.x,
                  rightThruster.y,
                  rightThruster.z,
                  1,
                  fireMotion.x,
                  fireMotion.y,
                  fireMotion.z,
                  0.05
               );
               serverLevel.sendParticles(
                  particleOptions,
                  leftThruster.x,
                  leftThruster.y,
                  leftThruster.z,
                  1,
                  fireMotion.x,
                  fireMotion.y,
                  fireMotion.z,
                  0.05
               );
            }
         } else {
            level.addParticle(
               particleOptions,
               rightThruster.x,
               rightThruster.y,
               rightThruster.z,
               fireMotion.x,
               fireMotion.y,
               fireMotion.z
            );
            level.addParticle(
               particleOptions,
               leftThruster.x,
               leftThruster.y,
               leftThruster.z,
               fireMotion.x,
               fireMotion.y,
               fireMotion.z
            );
         }
      }
   }
}
