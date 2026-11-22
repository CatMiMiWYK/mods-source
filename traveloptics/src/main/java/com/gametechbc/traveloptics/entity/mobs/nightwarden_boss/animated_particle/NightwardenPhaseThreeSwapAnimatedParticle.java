package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class NightwardenPhaseThreeSwapAnimatedParticle {
   public static void handlePhaseTwoToThreeAnimatedParticles(NightwardenBossEntity boss, int elapsed) {
      if (!boss.level().isClientSide) {
         Vec3 forward = boss.getLookAngle().normalize();
         Vec3 particleCenter = boss.position().add(forward.scale(1.4)).add(0.0, 3.0, 0.0);
         RandomSource random = boss.getRandom();
         if (elapsed >= 165 && elapsed <= 220) {
            for (int i = 0; i < 8; i++) {
               double angle = (double)i * Math.PI / 4.0 + (double)(elapsed - 165) * 0.02;
               double radius = 7.0 - (double)(elapsed - 165) * 0.06;
               if (radius < 1.0) {
                  radius = 1.0;
               }

               double xPos = boss.getX() + Math.cos(angle) * radius;
               double zPos = boss.getZ() + Math.sin(angle) * radius;
               BlockPos groundPos = new BlockPos((int)xPos, (int)boss.getY() - 1, (int)zPos);

               while (boss.level().isEmptyBlock(groundPos) && groundPos.getY() > boss.level().getMinBuildHeight()) {
                  groundPos = groundPos.below();
               }

               double startY = (double)groundPos.getY() + 1.0;
               double yOffset = Math.min(3.0, (double)(elapsed - 165) * 0.15);
               Vec3 particlePos = new Vec3(xPos, startY + yOffset, zPos);
               Vec3 direction = particleCenter.subtract(particlePos).normalize().scale(0.18);
               if (i % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT,
                     particlePos.x,
                     particlePos.y,
                     particlePos.z,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.02,
                     true
                  );
               } else if (i % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
                     particlePos.x,
                     particlePos.y,
                     particlePos.z,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.02,
                     true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT,
                     particlePos.x,
                     particlePos.y,
                     particlePos.z,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.02,
                     true
                  );
               }
            }

            for (int i = 0; i < 2; i++) {
               double offsetX = random.nextDouble() * 0.6 - 0.3;
               double offsetY = random.nextDouble() * 0.6 - 0.3;
               double offsetZ = random.nextDouble() * 0.6 - 0.3;
               MagicManager.spawnParticles(
                  boss.level(),
                  TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT,
                  particleCenter.x + offsetX,
                  particleCenter.y + offsetY,
                  particleCenter.z + offsetZ,
                  0,
                  0.0,
                  0.0,
                  0.0,
                  0.01,
                  true
               );
            }
         }

         if (elapsed >= 221 && elapsed <= 290) {
            int spiralCount = 5;

            for (int spiral = 0; spiral < spiralCount; spiral++) {
               double spiralOffset = (Math.PI * 2) / (double)spiralCount * (double)spiral;
               double theta = (double)(elapsed - 221) * 0.22 + spiralOffset;
               double progressFactor = (double)(elapsed - 221) / 70.0;
               double radiusx = 4.0 - progressFactor * 2.0;
               if (radiusx < 0.5) {
                  radiusx = 0.5;
               }

               double heightOffset = Math.sin((double)(elapsed - 221) * 0.15) * 0.7;
               double xPos = particleCenter.x + Math.cos(theta) * radiusx;
               double yPos = particleCenter.y + heightOffset;
               double zPos = particleCenter.z + Math.sin(theta) * radiusx;
               Vec3 particlePos = new Vec3(xPos, yPos, zPos);
               Vec3 direction = particleCenter.subtract(particlePos).normalize().scale(0.1);
               if (spiral % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT,
                     xPos,
                     yPos,
                     zPos,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.015,
                     true
                  );
               } else if (spiral % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.LIGHT_GOLD_GLOWING_ENCHANT,
                     xPos,
                     yPos,
                     zPos,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.015,
                     true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT,
                     xPos,
                     yPos,
                     zPos,
                     0,
                     direction.x,
                     direction.y,
                     direction.z,
                     0.015,
                     true
                  );
               }

               MagicManager.spawnParticles(
                  boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT, xPos, yPos, zPos, 0, 0.0, 0.0, 0.0, 0.01, true
               );
            }

            if (random.nextInt(5) < Math.min(4, (elapsed - 221) / 8)) {
               double offset = 0.8;
               double sparkX = particleCenter.x + (random.nextDouble() * offset * 2.0 - offset);
               double sparkY = particleCenter.y + (random.nextDouble() * offset * 2.0 - offset);
               double sparkZ = particleCenter.z + (random.nextDouble() * offset * 2.0 - offset);
               MagicManager.spawnParticles(
                  boss.level(), TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT, sparkX, sparkY, sparkZ, 0, 0.0, 0.0, 0.0, 0.02, true
               );
            }
         }

         if (elapsed >= 291 && elapsed <= 345) {
            double pulsePhase = (double)(elapsed - 291) / 4.0;
            double pulseSize = 0.4 + 0.3 * Math.sin(pulsePhase);
            int particleCount = 12 + (elapsed - 291) / 8;

            for (int i = 0; i < particleCount; i++) {
               double orbitSpeed = 0.4 + (double)(elapsed - 291) / 70.0;
               double anglex = (double)i * ((Math.PI * 2) / (double)particleCount) + (double)elapsed * orbitSpeed * 0.06;
               double shrinkFactor = Math.max(0.5, 1.0 - (double)(elapsed - 291) / 54.0 * 0.5);
               double orbitRadius = 1.5 * shrinkFactor;
               double xPos = particleCenter.x + Math.cos(anglex) * orbitRadius;
               double yPos = particleCenter.y + Math.sin(anglex) * orbitRadius * 0.5;
               double zPos = particleCenter.z + Math.sin(anglex) * orbitRadius;
               double tangentX = -Math.sin(anglex) * 0.07 * orbitSpeed;
               double tangentY = Math.cos(anglex) * 0.035 * orbitSpeed;
               double tangentZ = Math.cos(anglex) * 0.07 * orbitSpeed;
               if (i % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, xPos, yPos, zPos, 0, tangentX, tangentY, tangentZ, 0.015, true
                  );
               } else if (i % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.LIGHT_GOLD_GLOWING_ENCHANT, xPos, yPos, zPos, 0, tangentX, tangentY, tangentZ, 0.015, true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT, xPos, yPos, zPos, 0, tangentX, tangentY, tangentZ, 0.015, true
                  );
               }
            }

            for (int ix = 0; ix < 3; ix++) {
               double coreX = particleCenter.x + (random.nextDouble() * pulseSize * 2.0 - pulseSize);
               double coreY = particleCenter.y + (random.nextDouble() * pulseSize * 2.0 - pulseSize);
               double coreZ = particleCenter.z + (random.nextDouble() * pulseSize * 2.0 - pulseSize);
               if (ix % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, coreX, coreY, coreZ, 0, 0.0, 0.0, 0.0, 0.015, true
                  );
               } else if (ix % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT, coreX, coreY, coreZ, 0, 0.0, 0.0, 0.0, 0.015, true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT, coreX, coreY, coreZ, 0, 0.0, 0.0, 0.0, 0.015, true
                  );
               }
            }

            if (elapsed >= 310) {
               int tendrilCount = Math.min(8, (elapsed - 310) / 4);

               for (int ixx = 0; ixx < tendrilCount; ixx++) {
                  double thetax = (Math.PI * 2) * random.nextDouble();
                  double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
                  double tendrilLength = 0.8 + random.nextDouble() * 0.6;
                  double xDir = Math.sin(phi) * Math.cos(thetax) * tendrilLength;
                  double yDir = Math.sin(phi) * Math.sin(thetax) * tendrilLength;
                  double zDir = Math.cos(phi) * tendrilLength;
                  int segments = 6;

                  for (int seg = 0; seg < segments; seg++) {
                     double factor = (double)seg / (double)segments;
                     double xPos = particleCenter.x + xDir * factor;
                     double yPos = particleCenter.y + yDir * factor;
                     double zPos = particleCenter.z + zDir * factor;
                     if (ixx % 3 == 0) {
                        MagicManager.spawnParticles(
                           boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, xPos, yPos, zPos, 0, 0.0, 0.0, 0.0, 0.01, true
                        );
                     } else if (ixx % 3 == 1) {
                        MagicManager.spawnParticles(
                           boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT, xPos, yPos, zPos, 0, 0.0, 0.0, 0.0, 0.01, true
                        );
                     } else {
                        MagicManager.spawnParticles(
                           boss.level(), TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT, xPos, yPos, zPos, 0, 0.0, 0.0, 0.0, 0.01, true
                        );
                     }
                  }
               }
            }
         }

         if (elapsed == 346) {
            for (int ixx = 0; ixx < 80; ixx++) {
               double thetax = (Math.PI * 2) * random.nextDouble();
               double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
               double xDir = Math.sin(phi) * Math.cos(thetax);
               double yDir = Math.sin(phi) * Math.sin(thetax);
               double zDir = Math.cos(phi);
               Vec3 dir = new Vec3(xDir, yDir, zDir).normalize().scale(0.3);
               if (ixx % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               } else if (ixx % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               }
            }
         }

         if (elapsed == 355) {
            for (int ixxx = 0; ixxx < 100; ixxx++) {
               double thetax = (Math.PI * 2) * random.nextDouble();
               double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
               double xDir = Math.sin(phi) * Math.cos(thetax);
               double yDir = Math.sin(phi) * Math.sin(thetax);
               double zDir = Math.cos(phi);
               Vec3 dir = new Vec3(xDir, yDir, zDir).normalize().scale(0.4);
               if (ixxx % 3 == 0) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               } else if (ixxx % 3 == 1) {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               } else {
                  MagicManager.spawnParticles(
                     boss.level(),
                     TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT,
                     particleCenter.x,
                     particleCenter.y,
                     particleCenter.z,
                     0,
                     dir.x,
                     dir.y,
                     dir.z,
                     0.05,
                     true
                  );
               }
            }

            int ringParticles = 50;

            for (int ixxxx = 0; ixxxx < ringParticles; ixxxx++) {
               double anglex = (double)(ixxxx * 2) * Math.PI / (double)ringParticles;
               double xDir = Math.cos(anglex) * 0.45;
               double yDir = 0.05;
               double zDir = Math.sin(anglex) * 0.45;
               MagicManager.spawnParticles(
                  boss.level(),
                  TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT,
                  particleCenter.x,
                  particleCenter.y,
                  particleCenter.z,
                  0,
                  xDir,
                  yDir,
                  zDir,
                  0.05,
                  true
               );
            }
         }
      }
   }
}
