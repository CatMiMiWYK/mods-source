package com.gametechbc.traveloptics.api.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ElytraParticleManager {
   private static final double OFFSET_X = 0.4;
   private static final double OFFSET_Y = 0.7;
   private static final double OFFSET_Z = 0.2;
   private static final double PARTICLE_SPEED = -0.3;

   public static void spawnParticles(Player player, ParticleOptions particleOptions, int particleCount, boolean syncParticles) {
      Level level = player.level();
      Vec3 lookVec = player.getLookAngle().normalize();
      Vec3 rightThruster = player.position()
         .add(-lookVec.z * 0.4 + lookVec.x * 0.2, 0.7 + lookVec.y * 0.2, lookVec.x * 0.4 + lookVec.z * 0.2);
      Vec3 leftThruster = player.position()
         .add(lookVec.z * 0.4 + lookVec.x * 0.2, 0.7 + lookVec.y * 0.2, -lookVec.x * 0.4 + lookVec.z * 0.2);

      for (int i = 0; i < particleCount; i++) {
         double spreadX = (Math.random() - 0.5) * 0.4;
         double spreadY = (Math.random() - 0.5) * 0.15;
         double spreadZ = (Math.random() - 0.5) * 0.4;
         Vec3 motion = new Vec3(lookVec.x * -0.3 + spreadX, lookVec.y * -0.3 + spreadY, lookVec.z * -0.3 + spreadZ);
         if (syncParticles) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
               serverLevel.sendParticles(
                  particleOptions,
                  rightThruster.x,
                  rightThruster.y,
                  rightThruster.z,
                  1,
                  motion.x,
                  motion.y,
                  motion.z,
                  0.05
               );
               serverLevel.sendParticles(
                  particleOptions,
                  leftThruster.x,
                  leftThruster.y,
                  leftThruster.z,
                  1,
                  motion.x,
                  motion.y,
                  motion.z,
                  0.05
               );
            }
         } else {
            level.addParticle(
               particleOptions, rightThruster.x, rightThruster.y, rightThruster.z, motion.x, motion.y, motion.z
            );
            level.addParticle(
               particleOptions, leftThruster.x, leftThruster.y, leftThruster.z, motion.x, motion.y, motion.z
            );
         }
      }
   }
}
