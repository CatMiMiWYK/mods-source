package com.gametechbc.traveloptics.api.particle;

import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConnectedLineAnimatedParticle {
   public static void createParticleLineTo(
      Level level,
      LivingEntity startEntity,
      LivingEntity targetEntity,
      ConnectedLineAnimatedParticle.AnimationType animationType,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      Vec3 start = startEntity.position().add(0.0, (double)startEntity.getBbHeight() * 0.5, 0.0);
      Vec3 end = targetEntity.position().add(0.0, (double)targetEntity.getBbHeight() * 0.5, 0.0);
      switch (animationType) {
         case SPIRAL_CONVERGE:
            createSpiralConverge(level, start, end, tickCount, useMagicManager, primaryColor, secondaryColor);
            break;
         case SPIRAL_HELIX:
            createSpiralHelix(level, start, end, tickCount, useMagicManager, primaryColor, secondaryColor);
            break;
         case PULSING_LASER:
            createPulsingLaser(level, start, end, tickCount, useMagicManager, primaryColor, secondaryColor);
            break;
         case DUAL_BEAM:
            createDualBeam(level, start, end, tickCount, useMagicManager, primaryColor, secondaryColor);
      }
   }

   public static void createParticleLineTo(
      Level level,
      LivingEntity startEntity,
      LivingEntity targetEntity,
      ConnectedLineAnimatedParticle.AnimationType animationType,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor color
   ) {
      createParticleLineTo(level, startEntity, targetEntity, animationType, tickCount, useMagicManager, color, color);
   }

   public static void createParticleLineTo(
      Level level,
      LivingEntity startEntity,
      LivingEntity targetEntity,
      int animationType,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      ConnectedLineAnimatedParticle.AnimationType type = switch (animationType) {
         case 1 -> ConnectedLineAnimatedParticle.AnimationType.SPIRAL_CONVERGE;
         case 2 -> ConnectedLineAnimatedParticle.AnimationType.SPIRAL_HELIX;
         case 3 -> ConnectedLineAnimatedParticle.AnimationType.PULSING_LASER;
         case 4 -> ConnectedLineAnimatedParticle.AnimationType.DUAL_BEAM;
         default -> ConnectedLineAnimatedParticle.AnimationType.SPIRAL_CONVERGE;
      };
      createParticleLineTo(level, startEntity, targetEntity, type, tickCount, useMagicManager, primaryColor, secondaryColor);
   }

   public static void createParticleLineTo(
      Level level,
      LivingEntity startEntity,
      LivingEntity targetEntity,
      int animationType,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor color
   ) {
      createParticleLineTo(level, startEntity, targetEntity, animationType, tickCount, useMagicManager, color, color);
   }

   public static void createParticleLineTo(Level level, LivingEntity startEntity, LivingEntity targetEntity, int animationType, int tickCount) {
      createParticleLineTo(
         level,
         startEntity,
         targetEntity,
         animationType,
         tickCount,
         false,
         ConnectedLineAnimatedParticle.ParticleColor.GOLD,
         ConnectedLineAnimatedParticle.ParticleColor.PURPLE
      );
   }

   public static void createParticleLineTo(
      Level level,
      LivingEntity startEntity,
      LivingEntity targetEntity,
      ConnectedLineAnimatedParticle.AnimationType animationType,
      int tickCount,
      boolean useMagicManager
   ) {
      createParticleLineTo(
         level,
         startEntity,
         targetEntity,
         animationType,
         tickCount,
         useMagicManager,
         ConnectedLineAnimatedParticle.ParticleColor.GOLD,
         ConnectedLineAnimatedParticle.ParticleColor.PURPLE
      );
   }

   public static void createParticleLineTo(
      Level level, LivingEntity startEntity, LivingEntity targetEntity, int animationType, int tickCount, boolean useMagicManager
   ) {
      createParticleLineTo(
         level,
         startEntity,
         targetEntity,
         animationType,
         tickCount,
         useMagicManager,
         ConnectedLineAnimatedParticle.ParticleColor.GOLD,
         ConnectedLineAnimatedParticle.ParticleColor.PURPLE
      );
   }

   private static void createSpiralConverge(
      Level level,
      Vec3 start,
      Vec3 end,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      double distance = start.distanceTo(end);
      int particleCount = (int)Math.max(12.0, distance * 4.0);
      double globalTime = (double)tickCount * 0.2;
      Vec3 direction = end.subtract(start).normalize();
      Vec3 perpendicular1 = new Vec3(-direction.z, 0.0, direction.x).normalize();
      Vec3 perpendicular2 = direction.cross(perpendicular1).normalize();

      for (int i = 0; i < particleCount; i++) {
         double progress = (double)i / (double)(particleCount - 1);
         Vec3 basePos = start.lerp(end, progress);
         double spiralAngle = progress * Math.PI * 6.0 + globalTime * 2.0;
         double spiralRadius = 0.4 * (1.0 - progress) * (0.8 + 0.2 * Math.sin(globalTime + (double)i * 0.5));
         Vec3 spiralOffset = perpendicular1.scale(Math.cos(spiralAngle) * spiralRadius)
            .add(perpendicular2.scale(Math.sin(spiralAngle) * spiralRadius));
         Vec3 particlePos = basePos.add(spiralOffset);
         double travelWave = (globalTime * 1.5 + progress * Math.PI * 4.0) % (Math.PI * 2);
         if (Math.sin(travelWave + progress * Math.PI) > -0.5) {
            boolean useSecondary = progress > 0.7 || (i + tickCount / 4) % 6 < 3;
            ParticleOptions particle = useSecondary ? secondaryColor.toParticleOptions() : primaryColor.toParticleOptions();
            if (useMagicManager) {
               MagicManager.spawnParticles(level, particle, particlePos.x, particlePos.y, particlePos.z, 0, 0.0, 0.0, 0.0, 0.0, false);
            } else {
               level.addParticle(particle, particlePos.x, particlePos.y, particlePos.z, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   private static void createSpiralHelix(
      Level level,
      Vec3 start,
      Vec3 end,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      double distance = start.distanceTo(end);
      int particleCount = (int)Math.max(15.0, distance * 6.0);
      double globalTime = (double)tickCount * 0.1;
      Vec3 direction = end.subtract(start).normalize();
      Vec3 perpendicular1 = new Vec3(-direction.z, 0.0, direction.x).normalize();
      Vec3 perpendicular2 = direction.cross(perpendicular1).normalize();

      for (int i = 0; i < particleCount; i++) {
         double progress = (double)i / (double)(particleCount - 1);
         Vec3 basePos = start.lerp(end, progress);
         double helixAngle = progress * Math.PI * 4.0 + globalTime;
         double radius = 0.2 * (1.0 - Math.abs(progress - 0.5) * 2.0);
         Vec3 helixOffset = perpendicular1.scale(Math.cos(helixAngle) * radius).add(perpendicular2.scale(Math.sin(helixAngle) * radius));
         Vec3 particlePos = basePos.add(helixOffset);
         boolean useSecondary = (i + tickCount / 2) % 8 < 4;
         ParticleOptions particle = useSecondary ? secondaryColor.toParticleOptions() : primaryColor.toParticleOptions();
         if (useMagicManager) {
            MagicManager.spawnParticles(level, particle, particlePos.x, particlePos.y, particlePos.z, 0, 0.0, 0.0, 0.0, 0.0, false);
         } else {
            level.addParticle(particle, particlePos.x, particlePos.y, particlePos.z, 0.0, 0.0, 0.0);
         }
      }
   }

   private static void createPulsingLaser(
      Level level,
      Vec3 start,
      Vec3 end,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      double distance = start.distanceTo(end);
      int particleCount = (int)Math.max(8.0, distance * 4.0);
      double globalTime = (double)tickCount * 0.3;
      double pulse = Math.abs(Math.sin(globalTime));

      for (int i = 0; i < particleCount; i++) {
         double progress = (double)i / (double)(particleCount - 1);
         Vec3 particlePos = start.lerp(end, progress);
         double beamPulse = pulse * (1.0 - Math.abs(progress - 0.5) * 0.5);
         if (beamPulse > 0.3) {
            if (useMagicManager) {
               MagicManager.spawnParticles(
                  level, primaryColor.toParticleOptions(), particlePos.x, particlePos.y, particlePos.z, 0, 0.0, 0.0, 0.0, 0.0, false
               );
            } else {
               level.addParticle(primaryColor.toParticleOptions(), particlePos.x, particlePos.y, particlePos.z, 0.0, 0.0, 0.0);
            }

            if (beamPulse > 0.7) {
               Vec3 direction = end.subtract(start).normalize();
               Vec3 perpendicular = new Vec3(-direction.z, 0.0, direction.x).normalize();

               for (int j = 0; j < 4; j++) {
                  double angle = (double)j * Math.PI * 0.5 + globalTime;
                  Vec3 glowPos = particlePos.add(perpendicular.scale(Math.cos(angle) * 0.1)).add(0.0, Math.sin(angle) * 0.1, 0.0);
                  if (useMagicManager) {
                     MagicManager.spawnParticles(
                        level, secondaryColor.toParticleOptions(), glowPos.x, glowPos.y, glowPos.z, 0, 0.0, 0.0, 0.0, 0.0, false
                     );
                  } else {
                     level.addParticle(secondaryColor.toParticleOptions(), glowPos.x, glowPos.y, glowPos.z, 0.0, 0.0, 0.0);
                  }
               }
            }
         }
      }
   }

   private static void createDualBeam(
      Level level,
      Vec3 start,
      Vec3 end,
      int tickCount,
      boolean useMagicManager,
      ConnectedLineAnimatedParticle.ParticleColor primaryColor,
      ConnectedLineAnimatedParticle.ParticleColor secondaryColor
   ) {
      double distance = start.distanceTo(end);
      int particleCount = (int)Math.max(8.0, distance * 4.0);
      double globalTime = (double)tickCount * 0.2;
      Vec3 direction = end.subtract(start).normalize();
      Vec3 perpendicular = new Vec3(-direction.z, 0.0, direction.x).normalize();
      double beamSeparation = 0.2;

      for (int beam = 0; beam < 2; beam++) {
         double beamOffset = beam == 0 ? -beamSeparation : beamSeparation;
         Vec3 beamStart = start.add(perpendicular.scale(beamOffset));
         Vec3 beamEnd = end.add(perpendicular.scale(beamOffset));

         for (int i = 0; i < particleCount; i++) {
            double progress = (double)i / (double)(particleCount - 1);
            Vec3 particlePos = beamStart.lerp(beamEnd, progress);
            double travelWave = (globalTime + progress * Math.PI * 3.0 + (double)beam * Math.PI) % (Math.PI * 2);
            if (Math.sin(travelWave) > 0.0) {
               ParticleOptions particle = beam == 0 ? primaryColor.toParticleOptions() : secondaryColor.toParticleOptions();
               if (useMagicManager) {
                  MagicManager.spawnParticles(level, particle, particlePos.x, particlePos.y, particlePos.z, 0, 0.0, 0.0, 0.0, 0.0, false);
               } else {
                  level.addParticle(particle, particlePos.x, particlePos.y, particlePos.z, 0.0, 0.0, 0.0);
               }
            }
         }
      }
   }

   public static enum AnimationType {
      SPIRAL_CONVERGE(1),
      SPIRAL_HELIX(2),
      PULSING_LASER(3),
      DUAL_BEAM(4);

      private final int id;

      private AnimationType(int id) {
         this.id = id;
      }

      public int getId() {
         return this.id;
      }
   }

   public static class ParticleColor {
      private final Vector3f color;
      private final float scale;
      private final boolean hasPhysics;
      private final int lifespan;
      public static final ConnectedLineAnimatedParticle.ParticleColor PURPLE = new ConnectedLineAnimatedParticle.ParticleColor(
         0.631373F, 0.32549F, 0.996078F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor GOLD = new ConnectedLineAnimatedParticle.ParticleColor(
         0.996F, 0.843F, 0.325F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor RED = new ConnectedLineAnimatedParticle.ParticleColor(
         0.996F, 0.325F, 0.325F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor BLUE = new ConnectedLineAnimatedParticle.ParticleColor(
         0.325F, 0.325F, 0.996F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor GREEN = new ConnectedLineAnimatedParticle.ParticleColor(
         0.325F, 0.996F, 0.325F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor WHITE = new ConnectedLineAnimatedParticle.ParticleColor(1.0F, 1.0F, 1.0F, 0.06F, false, 1);
      public static final ConnectedLineAnimatedParticle.ParticleColor BLOOD_RED = new ConnectedLineAnimatedParticle.ParticleColor(
         0.545F, 0.0F, 0.0F, 0.06F, false, 1
      );
      public static final ConnectedLineAnimatedParticle.ParticleColor DARK_ORANGE = new ConnectedLineAnimatedParticle.ParticleColor(
         1.0F, 0.549F, 0.0F, 0.06F, false, 1
      );

      public ParticleColor(Vector3f color, float scale, boolean hasPhysics, int lifespan) {
         this.color = color;
         this.scale = scale;
         this.hasPhysics = hasPhysics;
         this.lifespan = lifespan;
      }

      public ParticleColor(float r, float g, float b, float scale, boolean hasPhysics, int lifespan) {
         this(new Vector3f(r, g, b), scale, hasPhysics, lifespan);
      }

      public ParticleOptions toParticleOptions() {
         return new GlowingEnchantmentParticleOptions(this.color, this.scale, this.hasPhysics, this.lifespan);
      }
   }
}
