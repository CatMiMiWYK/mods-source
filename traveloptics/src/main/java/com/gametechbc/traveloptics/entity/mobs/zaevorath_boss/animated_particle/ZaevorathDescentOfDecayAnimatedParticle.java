package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.animated_particle;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public class ZaevorathDescentOfDecayAnimatedParticle {
   public static void descentChargeAnimation(ZaevorathBossEntity zaevorath, int animTick) {
      if (!zaevorath.level().isClientSide) {
         RandomSource random = zaevorath.getRandom();
         Vector3f color = zaevorath.getShieldColorVector3f();
         if (animTick <= 65) {
            double progress = Math.min(1.0, (double)(animTick - 1) / 64.0);
            ParticleOptions glowParticle = new GlowingEnchantmentParticleOptions(color, 0.17F, false, 10);
            ParticleOptions glowParticleShort = new GlowingEnchantmentParticleOptions(color, 0.12F, false, 6);
            spawnGroundRing(zaevorath, progress, animTick, glowParticle, glowParticleShort, random);
            spawnRisingStreaks(zaevorath, progress, animTick, glowParticle, random);
            spawnOrbitingRing(zaevorath, progress, animTick, glowParticle, glowParticleShort);
            spawnUpwardBeam(zaevorath, progress, animTick, glowParticle, glowParticleShort, random);
         }

         if (animTick > 65 && animTick <= 85) {
            ParticleOptions castParticle = new GlowingEnchantmentParticleOptions(color, 0.17F, false, 18);
            ParticleOptions castParticleShort = new GlowingEnchantmentParticleOptions(color, 0.14F, false, 12);
            spawnCastAnimation(zaevorath, animTick, castParticle, castParticleShort, random);
         }
      }
   }

   private static void spawnGroundRing(
      ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random
   ) {
      double ringRadius = 4.0 + progress * 9.0;
      double pulse = Math.sin((double)animTick * 0.4) * 0.7;
      ringRadius += pulse;
      int particlesInRing = 24 + (int)(progress * 18.0);

      for (int i = 0; i < particlesInRing; i++) {
         double angle = (double)i / (double)particlesInRing * Math.PI * 2.0;
         double x = zaevorath.getX() + ringRadius * Math.cos(angle);
         double z = zaevorath.getZ() + ringRadius * Math.sin(angle);
         double y = zaevorath.getY() + 0.1;
         double velY = 0.04 + random.nextDouble() * 0.05;
         MagicManager.spawnParticles(zaevorath.level(), particle, x, y, z, 1, 0.0, velY, 0.0, 0.1, true);
      }

      if (progress > 0.3) {
         double innerRadius = 3.0 + progress * 4.0;
         double rotationOffset = (double)animTick * 0.12;
         int innerCount = 14 + (int)(progress * 10.0);

         for (int i = 0; i < innerCount; i++) {
            double angle = (double)i / (double)innerCount * Math.PI * 2.0 - rotationOffset;
            double x = zaevorath.getX() + innerRadius * Math.cos(angle);
            double z = zaevorath.getZ() + innerRadius * Math.sin(angle);
            double y = zaevorath.getY() + 0.15;
            MagicManager.spawnParticles(zaevorath.level(), shortParticle, x, y, z, 1, 0.0, 0.03, 0.0, 0.08, true);
         }
      }
   }

   private static void spawnRisingStreaks(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, RandomSource random) {
      if (!(progress < 0.2)) {
         int streakCount = 4 + (int)(progress * 4.0);
         double streakRadius = 5.0 + progress * 6.0;
         double maxHeight = 6.0 + progress * 17.0;

         for (int s = 0; s < streakCount; s++) {
            double baseAngle = (double)s / (double)streakCount * Math.PI * 2.0 + (double)animTick * 0.06;
            double x = zaevorath.getX() + streakRadius * Math.cos(baseAngle);
            double z = zaevorath.getZ() + streakRadius * Math.sin(baseAngle);
            double segmentTop = maxHeight * ((double)(animTick % 10) / 10.0 + progress);
            int heightSteps = (int)(Math.min(segmentTop, maxHeight) / 1.2);

            for (int h = 0; h < heightSteps; h++) {
               double y = zaevorath.getY() + (double)h * 1.2;
               double wobble = Math.sin((double)h * 0.8 + (double)animTick * 0.15) * 0.4;
               MagicManager.spawnParticles(zaevorath.level(), particle, x + wobble, y, z + wobble, 1, 0.0, 0.05 + random.nextDouble() * 0.04, 0.0, 0.12, true);
            }
         }
      }
   }

   private static void spawnOrbitingRing(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle) {
      double orbitRadius = 6.0 + progress * 4.0;
      double orbitSpeed = 0.08 + progress * 0.1;
      double tiltAngle = Math.PI / 6;
      double verticalCenter = 4.0 + progress * 3.0;
      int orbitParticles = 26 + (int)(progress * 14.0);

      for (int i = 0; i < orbitParticles; i++) {
         double angle = (double)i / (double)orbitParticles * Math.PI * 2.0 + (double)animTick * orbitSpeed;
         double flatX = orbitRadius * Math.cos(angle);
         double flatZ = orbitRadius * Math.sin(angle);
         double flatY = orbitRadius * Math.sin(angle) * Math.sin(tiltAngle);
         double x = zaevorath.getX() + flatX;
         double y = zaevorath.getY() + verticalCenter + flatY;
         double z = zaevorath.getZ() + flatZ * Math.cos(tiltAngle);
         MagicManager.spawnParticles(zaevorath.level(), particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.15, true);
      }

      if (progress > 0.5) {
         double innerOrbitRadius = 4.0 + progress * 2.0;
         int innerCount = 18 + (int)(progress * 10.0);

         for (int i = 0; i < innerCount; i++) {
            double angle = (double)i / (double)innerCount * Math.PI * 2.0 - (double)animTick * orbitSpeed * 1.3;
            double x = zaevorath.getX() + innerOrbitRadius * Math.cos(angle);
            double y = zaevorath.getY() + verticalCenter + 2.0 + innerOrbitRadius * 0.3 * Math.sin(angle);
            double z = zaevorath.getZ() + innerOrbitRadius * Math.sin(angle);
            MagicManager.spawnParticles(zaevorath.level(), shortParticle, x, y, z, 1, 0.0, 0.0, 0.0, 0.1, true);
         }
      }
   }

   private static void spawnUpwardBeam(
      ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random
   ) {
      if (!(progress < 0.4)) {
         double beamProgress = (progress - 0.4) / 0.6;
         double beamHeight = beamProgress * 21.0;
         int segments = (int)(beamHeight / 1.2);

         for (int s = 0; s < segments; s++) {
            double y = zaevorath.getY() + (double)s * 1.2;
            double wobbleAngle = (double)s * 0.5 + (double)animTick * 0.2;
            double wobbleRadius = 0.6 - (double)s / (beamHeight + 1.0) * 0.5;
            double x = zaevorath.getX() + wobbleRadius * Math.cos(wobbleAngle);
            double z = zaevorath.getZ() + wobbleRadius * Math.sin(wobbleAngle);
            if (s % 2 == 0) {
               MagicManager.spawnParticles(zaevorath.level(), particle, x, y, z, 1, 0.0, 0.06, 0.0, 0.1, true);
            } else {
               MagicManager.spawnParticles(zaevorath.level(), shortParticle, x, y, z, 1, 0.0, 0.05, 0.0, 0.08, true);
            }
         }

         if (beamProgress > 0.7 && random.nextInt(3) == 0) {
            double tipY = zaevorath.getY() + beamHeight;

            for (int i = 0; i < 4; i++) {
               double sparkX = zaevorath.getX() + (random.nextDouble() - 0.5) * 2.5;
               double sparkZ = zaevorath.getZ() + (random.nextDouble() - 0.5) * 2.5;
               MagicManager.spawnParticles(
                  zaevorath.level(),
                  particle,
                  sparkX,
                  tipY,
                  sparkZ,
                  1,
                  (random.nextDouble() - 0.5) * 0.12,
                  0.09,
                  (random.nextDouble() - 0.5) * 0.12,
                  0.15,
                  true
               );
            }
         }
      }
   }

   private static void spawnCastAnimation(
      ZaevorathBossEntity zaevorath, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random
   ) {
      double castProgress = (double)(animTick - 65) / 20.0;
      double collapsingRadius = 13.0 * (1.0 - castProgress);
      if (collapsingRadius > 0.5) {
         int ringCount = 30;

         for (int i = 0; i < ringCount; i++) {
            double angle = (double)i / (double)ringCount * Math.PI * 2.0 + (double)animTick * 0.2;
            double x = zaevorath.getX() + collapsingRadius * Math.cos(angle);
            double z = zaevorath.getZ() + collapsingRadius * Math.sin(angle);
            double y = zaevorath.getY() + 0.2;
            double velX = (zaevorath.getX() - x) * 0.04;
            double velZ = (zaevorath.getZ() - z) * 0.04;
            double velY = 0.08 + castProgress * 0.12;
            MagicManager.spawnParticles(zaevorath.level(), particle, x, y, z, 1, velX, velY, velZ, 0.1, true);
         }
      }

      double orbitRadius = 10.0 * (1.0 - castProgress * 0.8);
      double orbitSpeed = 0.25 + castProgress * 0.3;
      int orbitCount = 22;

      for (int i = 0; i < orbitCount; i++) {
         double angle = (double)i / (double)orbitCount * Math.PI * 2.0 + (double)animTick * orbitSpeed;
         double x = zaevorath.getX() + orbitRadius * Math.cos(angle);
         double z = zaevorath.getZ() + orbitRadius * Math.sin(angle);
         double y = zaevorath.getY() + 4.0 + castProgress * 10.0;
         double velX = (zaevorath.getX() - x) * 0.05;
         double velZ = (zaevorath.getZ() - z) * 0.05;
         double velY = 0.12 + castProgress * 0.18;
         MagicManager.spawnParticles(zaevorath.level(), particle, x, y, z, 1, velX, velY, velZ, 0.12, true);
      }

      int beamSegments = 18;

      for (int s = 0; s < beamSegments; s++) {
         double y = zaevorath.getY() + (double)s * 1.2;
         double wobbleAngle = (double)s * 0.5 + (double)animTick * 0.35;
         double wobbleRadius = 0.6 * (1.0 - castProgress * 0.7);
         double x = zaevorath.getX() + wobbleRadius * Math.cos(wobbleAngle);
         double z = zaevorath.getZ() + wobbleRadius * Math.sin(wobbleAngle);
         MagicManager.spawnParticles(zaevorath.level(), s % 2 == 0 ? particle : shortParticle, x, y, z, 1, 0.0, 0.07 + castProgress * 0.05, 0.0, 0.12, true);
      }

      if (castProgress > 0.5) {
         double burstProgress = (castProgress - 0.5) / 0.5;
         double portalY = zaevorath.getY() + 21.0;
         int burstCount = 12 + (int)(burstProgress * 16.0);

         for (int i = 0; i < burstCount; i++) {
            double angle = (double)i / (double)burstCount * Math.PI * 2.0 + (double)animTick * 0.15;
            double burstRadius = 2.0 + burstProgress * 8.0;
            double x = zaevorath.getX() + burstRadius * Math.cos(angle);
            double z = zaevorath.getZ() + burstRadius * Math.sin(angle);
            double velX = Math.cos(angle) * (0.08 + burstProgress * 0.1);
            double velZ = Math.sin(angle) * (0.08 + burstProgress * 0.1);
            double velY = (random.nextDouble() - 0.5) * 0.06;
            MagicManager.spawnParticles(zaevorath.level(), particle, x, portalY, z, 1, velX, velY, velZ, 0.15, true);
         }

         if (random.nextInt(2) == 0) {
            for (int i = 0; i < 3; i++) {
               double sparkX = zaevorath.getX() + (random.nextDouble() - 0.5) * 3.0;
               double sparkZ = zaevorath.getZ() + (random.nextDouble() - 0.5) * 3.0;
               MagicManager.spawnParticles(
                  zaevorath.level(),
                  shortParticle,
                  sparkX,
                  portalY,
                  sparkZ,
                  1,
                  (random.nextDouble() - 0.5) * 0.15,
                  (random.nextDouble() - 0.5) * 0.1,
                  (random.nextDouble() - 0.5) * 0.15,
                  0.18,
                  true
               );
            }
         }
      }
   }
}
