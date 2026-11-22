package com.gametechbc.traveloptics.entity.mobs.confluct;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.gametechbc.traveloptics.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConfluctAcidAttackHelper {
   public static final Vector3f ACID_GREEN = TOGeneralUtils.hexToVector3f(7591680);

   public static void spawnSlamFlyingBlocks(ConfluctAcidEntity entity, Vec3 impactPos) {
      if (!entity.level().isClientSide) {
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerPos = BlockPos.containing(impactPos).below();
         int searchRadius = 3;

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
               for (int y = -1; y <= 1; y++) {
                  BlockPos checkPos = centerPos.offset(x, y, z);
                  BlockState blockState = entity.level().getBlockState(checkPos);
                  if (!blockState.isAir() && !blockState.liquid()) {
                     nearbyBlocks.add(blockState);
                  }
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            RandomSource rand = entity.getRandom();
            int blockCount = 10 + rand.nextInt(10);

            for (int i = 0; i < blockCount; i++) {
               BlockState randomBlock = nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), entity.level(), 35 + rand.nextInt(20), randomBlock, true, 2, 1
               );
               double spawnOffsetX = (rand.nextDouble() - 0.5) * 2.0;
               double spawnOffsetZ = (rand.nextDouble() - 0.5) * 2.0;
               flyingBlock.setPos(impactPos.x + spawnOffsetX, impactPos.y, impactPos.z + spawnOffsetZ);
               double angle = rand.nextDouble() * 2.0 * Math.PI;
               double vx = Math.cos(angle) * (0.4 + rand.nextDouble() * 0.6) + (rand.nextDouble() - 0.5) * 0.3;
               double vy = 0.6 + rand.nextDouble() * 0.5 + (rand.nextDouble() - 0.5) * 0.2;
               double vz = Math.sin(angle) * (0.4 + rand.nextDouble() * 0.6) + (rand.nextDouble() - 0.5) * 0.3;
               flyingBlock.setDeltaMovement(vx, vy, vz);
               entity.level().addFreshEntity(flyingBlock);
            }
         }
      }
   }

   public static void spawnSlamBlockParticles(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
      if (!entity.level().isClientSide) {
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerPos = BlockPos.containing(impactPos);
         int searchRadius = (int)Math.ceil((double)radius) + 1;

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
               BlockPos checkPos = centerPos.offset(x, -1, z);
               BlockState blockState = entity.level().getBlockState(checkPos);
               if (!blockState.isAir() && !blockState.liquid()) {
                  nearbyBlocks.add(blockState);
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            RandomSource rand = entity.getRandom();
            int particleCount = 40 + rand.nextInt(40);

            for (int i = 0; i < particleCount; i++) {
               double angle = rand.nextDouble() * 2.0 * Math.PI;
               double distance = rand.nextDouble() * (double)radius;
               double px = impactPos.x + Math.cos(angle) * distance;
               double py = impactPos.y + 0.1;
               double pz = impactPos.z + Math.sin(angle) * distance;
               BlockState randomBlock = nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
               double distanceFraction = distance / (double)radius;
               double velocityMultiplier = 0.3 + (1.0 - distanceFraction) * 0.7;
               double vx = Math.cos(angle) * velocityMultiplier * (0.1 + rand.nextDouble() * 0.15);
               double vy = 0.35 + rand.nextDouble() * 0.65;
               double vz = Math.sin(angle) * velocityMultiplier * (0.1 + rand.nextDouble() * 0.15);
               MagicManager.spawnParticles(
                  entity.level(), new BlockParticleOption(ParticleTypes.BLOCK, randomBlock), px, py, pz, 1, vx, vy, vz, 0.05, false
               );
            }
         }
      }
   }

   public static void spawnSlamElementBubbles(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
      if (!entity.level().isClientSide) {
         RandomSource rand = entity.getRandom();

         SimpleParticleType particle = switch (entity.getElement()) {
            case FIRE -> ParticleTypes.LAVA;
            case AQUA -> (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get();
            case NATURE -> (SimpleParticleType)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get();
         };
         int burstCount = 35 + rand.nextInt(20);

         for (int i = 0; i < burstCount; i++) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = rand.nextDouble() * (double)radius;
            double px = impactPos.x + Math.cos(angle) * distance;
            double py = impactPos.y + 0.1;
            double pz = impactPos.z + Math.sin(angle) * distance;
            double vx = (rand.nextDouble() - 0.5) * 0.15;
            double vy = 0.4 + rand.nextDouble() * 0.6;
            double vz = (rand.nextDouble() - 0.5) * 0.15;
            MagicManager.spawnParticles(entity.level(), particle, px, py, pz, 1, vx, vy, vz, 0.15, false);
         }

         int ringCount = 20;

         for (int i = 0; i < ringCount; i++) {
            double angle = (Math.PI * 2) / (double)ringCount * (double)i;
            double px = impactPos.x + Math.cos(angle) * (double)radius;
            double py = impactPos.y + 0.15;
            double pz = impactPos.z + Math.sin(angle) * (double)radius;
            double vx = Math.cos(angle) * (0.08 + rand.nextDouble() * 0.1);
            double vy = 0.35 + rand.nextDouble() * 0.45;
            double vz = Math.sin(angle) * (0.08 + rand.nextDouble() * 0.1);
            MagicManager.spawnParticles(entity.level(), particle, px, py, pz, 1, vx, vy, vz, 0.1, false);
         }
      }
   }

   public static void spawnSlamDustClouds(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
      if (!entity.level().isClientSide) {
         RandomSource rand = entity.getRandom();
         int ringCount = 15;

         for (int i = 0; i < ringCount; i++) {
            double angle = (Math.PI * 2) / (double)ringCount * (double)i;
            double distance = (double)radius * 0.6 + rand.nextDouble() * (double)radius * 0.4;
            Vec3 spawnPos = impactPos.add(Math.cos(angle) * distance, 0.2, Math.sin(angle) * distance);
            float size = 0.75F + rand.nextFloat() * 1.5F;
            float gravity = 0.02F + rand.nextFloat() * 0.025F;
            int age = 25 + rand.nextInt(20);
            double velX = Math.cos(angle) * (0.15 + rand.nextDouble() * 0.2);
            double velY = 0.05 + rand.nextDouble() * 0.1;
            double velZ = Math.sin(angle) * (0.15 + rand.nextDouble() * 0.2);
            MagicManager.spawnParticles(
               entity.level(),
               new CustomCozySmokeParticleOptions(size, gravity, age),
               spawnPos.x,
               spawnPos.y,
               spawnPos.z,
               1,
               velX,
               velY,
               velZ,
               0.0,
               true
            );
         }

         int innerCount = 8;

         for (int i = 0; i < innerCount; i++) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = 1.5 + rand.nextDouble() * 1.0;
            Vec3 spawnPos = impactPos.add(Math.cos(angle) * distance, 0.1, Math.sin(angle) * distance);
            float size = 0.5F + rand.nextFloat() * 0.6F;
            float gravity = 0.018F + rand.nextFloat() * 0.02F;
            int age = 35 + rand.nextInt(25);
            double velX = (rand.nextDouble() - 0.5) * 0.1;
            double velY = 0.06 + rand.nextDouble() * 0.12;
            double velZ = (rand.nextDouble() - 0.5) * 0.1;
            MagicManager.spawnParticles(
               entity.level(),
               new CustomCozySmokeParticleOptions(size, gravity, age),
               spawnPos.x,
               spawnPos.y,
               spawnPos.z,
               1,
               velX,
               velY,
               velZ,
               0.0,
               true
            );
         }
      }
   }

   public static void spawnSwipeTrail(ConfluctAcidEntity entity, float progress, boolean rightSwipe) {
      if (!entity.level().isClientSide) {
         double swipeRadius = 3.5;
         float smokeMaxSize = 2.5F;
         float smokeMinSize = 1.25F;
         int smokeBaseCount = 2;
         int smokeExtraRandom = 2;
         int blockBaseCount = 12;
         int blockExtraRandom = 8;
         Vec3 entityPos = entity.position();
         Vec3 lookDir = entity.getLookAngle();
         Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
         Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         double startAngle = rightSwipe ? Math.PI / 2 : -Math.PI / 2;
         double angle = startAngle + (0.0 - startAngle) * (double)progress;
         double localX = Math.sin(angle) * swipeRadius;
         double localZ = Math.cos(angle) * swipeRadius;
         Vec3 trailPos = entityPos.add(right.scale(localX)).add(forward.scale(localZ)).add(0.0, 0.1, 0.0);
         RandomSource rand = entity.getRandom();
         float currentSize = smokeMaxSize - (smokeMaxSize - smokeMinSize) * progress;
         int smokeCount = smokeBaseCount + rand.nextInt(smokeExtraRandom);

         for (int i = 0; i < smokeCount; i++) {
            float size = currentSize * (0.85F + rand.nextFloat() * 0.3F);
            float gravity = 0.015F + rand.nextFloat() * 0.015F;
            int age = 18 + rand.nextInt(12);
            double swipeDir = rightSwipe ? 1.0 : -1.0;
            double velX = right.x * swipeDir * (0.06 + rand.nextDouble() * 0.08) + (rand.nextDouble() - 0.5) * 0.05;
            double velY = 0.02 + rand.nextDouble() * 0.04;
            double velZ = right.z * swipeDir * (0.06 + rand.nextDouble() * 0.08) + (rand.nextDouble() - 0.5) * 0.05;
            MagicManager.spawnParticles(
               entity.level(),
               new CustomCozySmokeParticleOptions(size, gravity, age),
               trailPos.x + (rand.nextDouble() - 0.5) * 0.6,
               trailPos.y,
               trailPos.z + (rand.nextDouble() - 0.5) * 0.6,
               1,
               velX,
               velY,
               velZ,
               0.0,
               false
            );
         }

         spawnSwipeBlockParticles(entity, trailPos, blockBaseCount, blockExtraRandom);
      }
   }

   private static void spawnSwipeBlockParticles(ConfluctAcidEntity entity, Vec3 trailPos, int baseCount, int extraRandom) {
      List<BlockState> nearbyBlocks = new ArrayList<>();
      BlockPos centerPos = BlockPos.containing(trailPos).below();

      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            BlockPos checkPos = centerPos.offset(x, 0, z);
            BlockState blockState = entity.level().getBlockState(checkPos);
            if (!blockState.isAir() && !blockState.liquid()) {
               nearbyBlocks.add(blockState);
            }
         }
      }

      if (!nearbyBlocks.isEmpty()) {
         RandomSource rand = entity.getRandom();
         int particleCount = baseCount + rand.nextInt(extraRandom);
         Vec3 entityCenter = entity.position().add(0.0, 0.1, 0.0);
         Vec3 outwardDir = trailPos.subtract(entityCenter);
         outwardDir = new Vec3(outwardDir.x, 0.0, outwardDir.z).normalize();

         for (int i = 0; i < particleCount; i++) {
            BlockState randomBlock = nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            double horizontalSpeed = 0.55 + rand.nextDouble() * 0.65;
            double velX = outwardDir.x * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.12;
            double velY = 0.35 + rand.nextDouble() * 0.45;
            double velZ = outwardDir.z * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.5;
            MagicManager.spawnParticles(
               entity.level(),
               new BlockParticleOption(ParticleTypes.BLOCK, randomBlock),
               trailPos.x + (rand.nextDouble() - 0.5) * 0.5,
               trailPos.y,
               trailPos.z + (rand.nextDouble() - 0.5) * 0.5,
               1,
               velX,
               velY,
               velZ,
               0.0,
               false
            );
         }
      }
   }

   public static void spawnLaserChargingParticles(ConfluctAcidEntity confluctAcid) {
      RandomSource rand = confluctAcid.getRandom();
      Vector3f c = confluctAcid.getElementColorVector3f();
      double radius = 4.0;
      int particleCount = 2;
      double targetX = confluctAcid.getX();
      double targetY = confluctAcid.getY() + (double)confluctAcid.getBbHeight() / 2.0;
      double targetZ = confluctAcid.getZ();

      for (int i = 0; i < particleCount; i++) {
         double theta = rand.nextDouble() * 2.0 * Math.PI;
         double phi = Math.acos(2.0 * rand.nextDouble() - 1.0);
         double offsetX = radius * Math.sin(phi) * Math.cos(theta);
         double offsetY = radius * Math.sin(phi) * Math.sin(theta);
         double offsetZ = radius * Math.cos(phi);
         double spawnX = confluctAcid.getX() + offsetX;
         double spawnY = targetY + offsetY;
         double spawnZ = confluctAcid.getZ() + offsetZ;
         if (confluctAcid.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
               new ChargingTrailDepthParticleOptions(c.x, c.y, c.z, 10, true, false, 0.85F), spawnX, spawnY, spawnZ, 0, targetX, targetY, targetZ, 1.0
            );
         }
      }
   }

   public static void spawnLaserReleaseParticles(ConfluctAcidEntity confluctAcid) {
      RandomSource rand = confluctAcid.getRandom();
      Vector3f c = confluctAcid.getElementColorVector3f();
      double radius = 8.0;
      int particleCount = 3;
      double spawnX = confluctAcid.getX();
      double spawnY = confluctAcid.getY() + (double)confluctAcid.getBbHeight() / 2.0;
      double spawnZ = confluctAcid.getZ();

      for (int i = 0; i < particleCount; i++) {
         double theta = rand.nextDouble() * 2.0 * Math.PI;
         double phi = Math.acos(2.0 * rand.nextDouble() - 1.0);
         double offsetX = radius * Math.sin(phi) * Math.cos(theta);
         double offsetY = radius * Math.sin(phi) * Math.sin(theta);
         double offsetZ = radius * Math.cos(phi);
         double targetX = confluctAcid.getX() + offsetX;
         double targetY = spawnY + offsetY;
         double targetZ = confluctAcid.getZ() + offsetZ;
         if (confluctAcid.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
               new ChargingTrailDepthParticleOptions(c.x, c.y, c.z, 7, false, false, 0.85F), spawnX, spawnY, spawnZ, 0, targetX, targetY, targetZ, 1.0
            );
         }
      }
   }

   public static void spawnSpinParticles(ConfluctAcidEntity entity, int animTick) {
      if (!entity.level().isClientSide) {
         RandomSource rand = entity.getRandom();
         Vec3 center = entity.position().add(0.0, 0.1, 0.0);

         for (int i = 0; i < 4; i++) {
            double a = Math.toRadians((double)(animTick - i * 2) * -18.0);
            double x = center.x + Math.cos(a) * 3.0;
            double z = center.z + Math.sin(a) * 3.0;
            Vec3 pos = new Vec3(x, center.y, z);
            float size = (1.0F - (float)i * 0.1F) * (0.85F + rand.nextFloat() * 0.3F);
            float gravity = 0.015F + rand.nextFloat() * 0.015F;
            int age = 10 + rand.nextInt(5);
            double tanX = -Math.sin(a) * (0.06 + rand.nextDouble() * 0.04);
            double tanZ = Math.cos(a) * (0.06 + rand.nextDouble() * 0.04);

            for (int s = 0; s < 2 + rand.nextInt(2); s++) {
               MagicManager.spawnParticles(
                  entity.level(),
                  new CustomCozySmokeParticleOptions(size, gravity, age),
                  x + (rand.nextDouble() - 0.5) * 0.4,
                  pos.y,
                  z + (rand.nextDouble() - 0.5) * 0.4,
                  1,
                  tanX,
                  0.01 + rand.nextDouble() * 0.02,
                  tanZ,
                  0.0,
                  false
               );
            }

            spawnSpinBlockParticles(entity, pos, 2, 2);
         }

         for (int i = 0; i < 6; i++) {
            double a = Math.toRadians((double)(animTick - i * 2) * -27.0);
            double x = center.x + Math.cos(a) * 5.0;
            double z = center.z + Math.sin(a) * 5.0;
            Vec3 pos = new Vec3(x, center.y, z);
            float size = (1.4F - (float)i * 0.08F) * (0.85F + rand.nextFloat() * 0.3F);
            float gravity = 0.015F + rand.nextFloat() * 0.015F;
            int age = 10 + rand.nextInt(10);
            double tanX = -Math.sin(a) * (0.08 + rand.nextDouble() * 0.06);
            double tanZ = Math.cos(a) * (0.08 + rand.nextDouble() * 0.06);

            for (int s = 0; s < 2 + rand.nextInt(3); s++) {
               MagicManager.spawnParticles(
                  entity.level(),
                  new CustomCozySmokeParticleOptions(size, gravity, age),
                  x + (rand.nextDouble() - 0.5) * 0.6,
                  pos.y,
                  z + (rand.nextDouble() - 0.5) * 0.6,
                  1,
                  tanX,
                  0.01 + rand.nextDouble() * 0.02,
                  tanZ,
                  0.0,
                  true
               );
            }

            spawnSpinBlockParticles(entity, pos, 3, 3);
         }
      }
   }

   private static void spawnSpinBlockParticles(ConfluctAcidEntity entity, Vec3 trailPos, int baseCount, int extraRandom) {
      List<BlockState> nearbyBlocks = new ArrayList<>();
      BlockPos centerPos = BlockPos.containing(trailPos).below();

      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            BlockPos checkPos = centerPos.offset(x, 0, z);
            BlockState blockState = entity.level().getBlockState(checkPos);
            if (!blockState.isAir() && !blockState.liquid()) {
               nearbyBlocks.add(blockState);
            }
         }
      }

      if (!nearbyBlocks.isEmpty()) {
         RandomSource rand = entity.getRandom();
         int particleCount = baseCount + rand.nextInt(extraRandom);
         Vec3 entityCenter = entity.position().add(0.0, 0.1, 0.0);
         Vec3 outwardDir = new Vec3(trailPos.subtract(entityCenter).x, 0.0, trailPos.subtract(entityCenter).z).normalize();

         for (int i = 0; i < particleCount; i++) {
            BlockState randomBlock = nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            double horizontalSpeed = 0.55 + rand.nextDouble() * 0.65;
            double velX = outwardDir.x * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.12;
            double velY = 0.35 + rand.nextDouble() * 0.45;
            double velZ = outwardDir.z * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.5;
            MagicManager.spawnParticles(
               entity.level(),
               new BlockParticleOption(ParticleTypes.BLOCK, randomBlock),
               trailPos.x + (rand.nextDouble() - 0.5) * 0.5,
               trailPos.y,
               trailPos.z + (rand.nextDouble() - 0.5) * 0.5,
               1,
               velX,
               velY,
               velZ,
               0.0,
               false
            );
         }
      }
   }

   public static void spawnSpinFlingBlocks(ConfluctAcidEntity entity) {
      if (!entity.level().isClientSide) {
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerPos = BlockPos.containing(entity.position()).below();

         for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
               BlockPos checkPos = centerPos.offset(x, 0, z);
               BlockState blockState = entity.level().getBlockState(checkPos);
               if (!blockState.isAir() && !blockState.liquid()) {
                  nearbyBlocks.add(blockState);
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            RandomSource rand = entity.getRandom();
            int blockCount = 1 + rand.nextInt(2);

            for (int i = 0; i < blockCount; i++) {
               BlockState randomBlock = nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), entity.level(), 35 + rand.nextInt(20), randomBlock, true, 2, 1
               );
               double spawnAngle = rand.nextDouble() * 2.0 * Math.PI;
               double spawnX = entity.getX() + Math.cos(spawnAngle) * 3.0;
               double spawnZ = entity.getZ() + Math.sin(spawnAngle) * 3.0;
               flyingBlock.setPos(spawnX, entity.getY(), spawnZ);
               double outX = Math.cos(spawnAngle) * (0.5 + rand.nextDouble() * 0.5);
               double outZ = Math.sin(spawnAngle) * (0.5 + rand.nextDouble() * 0.5);
               double vy = 0.4 + rand.nextDouble() * 0.4;
               flyingBlock.setDeltaMovement(outX, vy, outZ);
               entity.level().addFreshEntity(flyingBlock);
            }
         }
      }
   }
}
