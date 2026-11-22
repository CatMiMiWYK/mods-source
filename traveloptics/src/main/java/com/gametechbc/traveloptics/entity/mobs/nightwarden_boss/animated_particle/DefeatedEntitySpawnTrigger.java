package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_defeated.NightwardenDefeatedEntity;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class DefeatedEntitySpawnTrigger {
   public static void handleBeginAgainAnimatedParticles(NightwardenDefeatedEntity boss, float animProgress, float currentAnimTime) {
      animProgress = Mth.clamp(animProgress, 0.0F, 1.0F);
      RandomSource random = boss.getRandom();
      double centerX = boss.getX();
      double centerY = boss.getY();
      double centerZ = boss.getZ();
      if (animProgress < 0.25F) {
         float t = animProgress * 4.0F;
         float baseRadius = 1.5F * t;
         int spiralArms = 3;

         for (int arm = 0; arm < spiralArms; arm++) {
            float offset = (float)arm * (float) (Math.PI * 2) / (float)spiralArms;

            for (int p = 0; p < 14; p++) {
               float progress = (float)p / 14.0F;
               float radius = baseRadius * progress;
               float angle = radius * 3.0F + offset + currentAnimTime * 0.05F;
               double x = centerX + Math.cos((double)angle) * (double)radius;
               double z = centerZ + Math.sin((double)angle) * (double)radius;
               double y = centerY + (double)(0.1F * progress);
               boss.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 0.0, 0.01, 0.0);
               if (random.nextFloat() < 0.25F) {
                  boss.level()
                     .addParticle(
                        TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE,
                        x,
                        y + 0.4,
                        z,
                        -Math.cos((double)angle) * 0.025,
                        -0.045,
                        -Math.sin((double)angle) * 0.025
                     );
               }

               if (random.nextFloat() < 0.1F) {
                  boss.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT, x, y + 0.3, z, 0.0, 0.08, 0.0);
               }
            }
         }
      } else if (animProgress < 0.5F) {
         float t = (animProgress - 0.25F) * 4.0F;
         float waveLength = 3.0F * t;

         for (int wave = 0; wave < 5; wave++) {
            float anglex = (float)wave * (float) (Math.PI * 2) / 5.0F;

            for (int i = 0; i < 10; i++) {
               float dist = waveLength * (float)i / 10.0F;
               double xx = centerX + Math.sin((double)anglex) * (double)dist;
               double zx = centerZ + Math.cos((double)anglex) * (double)dist;
               double yx = centerY + 0.1;
               boss.level()
                  .addParticle(
                     random.nextFloat() < 0.6F ? TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT : TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE,
                     xx,
                     yx,
                     zx,
                     0.0,
                     0.015,
                     0.0
                  );
               if (random.nextFloat() < 0.15F) {
                  boss.level()
                     .addParticle(
                        TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
                        xx,
                        yx + 0.3,
                        zx,
                        (random.nextDouble() - 0.5) * 0.2,
                        0.1,
                        (random.nextDouble() - 0.5) * 0.2
                     );
               }
            }
         }

         if (random.nextFloat() < 0.3F) {
            boss.level().addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, centerX, centerY + 0.3, centerZ, 0.0, 0.035, 0.0);
         }
      } else if (animProgress < 0.75F) {
         float t = (animProgress - 0.5F) * 4.0F;
         float spiralRadius = 1.1F - t * 0.5F;
         float columnHeight = 3.2F * t;

         for (int ix = 0; ix < 22; ix++) {
            float verticalRatio = (float)ix / 22.0F;
            float anglex = verticalRatio * 10.0F + currentAnimTime * 0.1F;
            float radial = spiralRadius * (1.0F - verticalRatio * 0.6F);
            double xx = centerX + Math.cos((double)anglex) * (double)radial;
            double zx = centerZ + Math.sin((double)anglex) * (double)radial;
            double yx = centerY + (double)(verticalRatio * columnHeight);
            ParticleOptions flare = random.nextFloat() < 0.4F
               ? TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT
               : TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT;
            boss.level().addParticle(flare, xx, yx, zx, 0.0, 0.01, 0.0);
         }

         if ((int)currentAnimTime % 5 == 0) {
            float orbitY = (float)(centerY + 1.4F + (double)(Mth.sin(currentAnimTime * 0.05F) * 0.3F));

            for (int ix = 0; ix < 20; ix++) {
               float anglex = (float)ix * (float) (Math.PI * 2) / 20.0F;
               double xx = centerX + Math.cos((double)anglex) * 1.7;
               double zx = centerZ + Math.sin((double)anglex) * 1.7;
               boss.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, xx, (double)orbitY, zx, 0.0, 0.01, 0.0);
               if (random.nextFloat() < 0.1F) {
                  boss.level().addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, xx, (double)orbitY + 0.3, zx, 0.0, 0.07, 0.0);
               }
            }
         }
      } else {
         float t = (animProgress - 0.75F) * 4.0F;
         if (t < 0.5F) {
            float radiusx = 2.5F * (1.0F - t * 1.2F);

            for (int ixx = 0; ixx < 28; ixx++) {
               float anglex = (float)ixx * (float) (Math.PI * 2) / 28.0F;
               double xx = centerX + Math.cos((double)anglex) * (double)radiusx;
               double zx = centerZ + Math.sin((double)anglex) * (double)radiusx;
               boss.level()
                  .addParticle(
                     random.nextFloat() < 0.5F ? TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE : TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT,
                     xx,
                     centerY + 0.2,
                     zx,
                     0.0,
                     0.09,
                     0.0
                  );
            }
         }

         for (int ixx = 0; ixx < 36; ixx++) {
            float angle = random.nextFloat() * (float) (Math.PI * 2);
            float dist = random.nextFloat() * 1.6F;
            double x = centerX + Math.cos((double)angle) * (double)dist;
            double z = centerZ + Math.sin((double)angle) * (double)dist;
            double y = centerY + (double)(random.nextFloat() * 2.8F);

            ParticleOptions particle = switch (random.nextInt(3)) {
               case 0 -> TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT;
               case 1 -> TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE;
               default -> TravelopticsParticleHelper.SHORT_LIGHT_RED_GLOWING_ENCHANT;
            };
            boss.level().addParticle(particle, x, y, z, 0.0, 0.13 + (double)random.nextFloat() * 0.15, 0.0);
         }

         if (t > 0.85F) {
            for (int ixx = 0; ixx < 16; ixx++) {
               double xx = centerX + (random.nextDouble() - 0.5) * 2.4;
               double yx = centerY + 1.0 + random.nextDouble() * 1.8;
               double zx = centerZ + (random.nextDouble() - 0.5) * 2.4;
               boss.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, xx, yx, zx, 0.0, 0.03, 0.0);
            }
         }
      }
   }
}
