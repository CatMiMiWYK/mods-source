package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.config.EntityConfig;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.EndEruptionEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone.NightwardenDropSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone.NightwardenExplodeCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slam_clone.NightwardenSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slash_clone.NightwardenSlashCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_spin_clone.NightwardenSpinCloneEntity;
import com.gametechbc.traveloptics.entity.projectiles.dimensional_spike.DimensionalSpikeEntity;
import com.gametechbc.traveloptics.entity.projectiles.dragon_spirit.DragonSpiritEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.particle.nightwarden_slash.NightwardenSlashParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NightwardenAttackHelper {

   public static void spawnSpikeRing(
      NightwardenBossEntity nightwarden, Vec3 center, double radius, int spikeCount, double minY, double maxY, int delay, LivingEntity owner
   ) {
      for (int k = 0; k < spikeCount; k++) {
         float angle = (float)k * (float) Math.PI * 2.0F / (float)spikeCount;
         double x = center.x + (double)Mth.cos(angle) * radius;
         double z = center.z + (double)Mth.sin(angle) * radius;
         float outwardRotation = (float)Math.toDegrees((double)angle) + 270.0F;
         spawnDimensionalSpike(nightwarden, x, z, minY, maxY, outwardRotation, delay, owner);
      }
   }

   public static void spawnDimensionalSpike(
      NightwardenBossEntity nightwarden, double x, double z, double minY, double maxY, float rotation, int delay, LivingEntity owner
   ) {
      BlockPos pos = BlockPos.containing(x, maxY, z);
      boolean foundGround = false;
      double yOffset = 0.0;
      float damage = nightwarden.getResurgenceScaledAttack() * EntityConfig.dimensionalSpikeDamageMultiplierFromBase.get().floatValue();

      do {
         BlockPos below = pos.below();
         if (nightwarden.level().getBlockState(below).isFaceSturdy(nightwarden.level(), below, Direction.UP)) {
            if (!nightwarden.level().isEmptyBlock(pos)) {
               VoxelShape shape = nightwarden.level().getBlockState(pos).getCollisionShape(nightwarden.level(), pos);
               if (!shape.isEmpty()) {
                  yOffset = shape.max(Axis.Y);
               }
            }

            foundGround = true;
            break;
         }

         pos = pos.below();
      } while (pos.getY() >= Mth.floor(minY) - 1);

      if (foundGround) {
         nightwarden.level()
            .addFreshEntity(new DimensionalSpikeEntity(nightwarden.level(), x, (double)pos.getY() + yOffset, z, rotation, delay, damage, owner));
      }
   }

   public static void playSound(NightwardenBossEntity nightwarden, int type, float volume) {
      if (type == 0) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING.get(), volume, (float)Mth.randomBetweenInclusive(nightwarden.getRandom(), 9, 13) * 0.1F);
      } else if (type == 1) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING_1.get(), volume, (float)Mth.randomBetweenInclusive(nightwarden.getRandom(), 9, 13) * 0.1F);
      } else if (type == 2) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING_HEAVY.get(), volume, 1.0F);
      } else if (type == 3) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_FINGER_SNAP.get(), volume, 1.0F);
      } else if (type == 4) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), volume, 1.0F);
      } else if (type == 5) {
         nightwarden.playSound((SoundEvent)ModSounds.ENDER_GUARDIAN_FIST.get(), volume, 1.0F);
      } else if (type == 6) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_WALK.get(), volume, 1.0F);
      } else if (type == 7) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM.get(), volume, 1.0F);
      } else if (type == 8) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM_CLONES.get(), volume, 1.0F);
      } else if (type == 9) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NOCTURNAL_UPLIFT.get(), volume, 1.0F);
      } else if (type == 10) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SUMMON_CLONE.get(), volume, 1.0F);
      } else if (type == 11) {
         nightwarden.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SUMMON_CLONE_1.get(), volume, 1.0F);
      }
   }

   public static void spawnTeleportParticles(Level level, Vec3 pos) {
      if (!level.isClientSide) {
         double width = 1.6;
         float height = 2.5F;

         for (int i = 0; i < 50; i++) {
            double x = pos.x + RandomSource.create().nextDouble() * width * 2.0 - width;
            double y = pos.y + (double)height + RandomSource.create().nextDouble() * (double)height * 1.2 * 2.0 - (double)height * 1.2;
            double z = pos.z + RandomSource.create().nextDouble() * width * 2.0 - width;
            double dx = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            double dy = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            double dz = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            MagicManager.spawnParticles(level, TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 1, dx, dy, dz, 0.3, true);
         }
      }
   }

   public static void spawnSlashVisual(
      NightwardenBossEntity nightwarden,
      float forwardOffset,
      float verticalOffset,
      float scale,
      boolean mirrored,
      boolean behind,
      boolean lockPitch,
      boolean ignorePitchPosition,
      int lifetime,
      boolean vertical
   ) {
      Vec3 forward = nightwarden.getForward();
      if (ignorePitchPosition) {
         forward = new Vec3(forward.x, 0.0, forward.z).normalize();
      }

      if (behind) {
         forward = forward.scale(-1.0);
      }

      if (vertical) {
         forward = new Vec3(0.0, 1.0, 0.0);
      }

      float reach = 2.0F * nightwarden.getScale();
      Vec3 hitLocation = nightwarden.getBoundingBox()
         .getCenter()
         .add(forward.multiply((double)reach, 0.5, (double)reach))
         .add(0.0, (double)(nightwarden.getBbHeight() * (verticalOffset - 0.5F)), 0.0);
      MagicManager.spawnParticles(
         nightwarden.level(),
         new NightwardenSlashParticleOptions((float)forward.x, (float)forward.y, (float)forward.z, mirrored, vertical, scale, lifetime),
         hitLocation.x,
         hitLocation.y,
         hitLocation.z,
         1,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   public static void spawnAdaptiveCloneSlash(NightwardenBossEntity nightwarden, boolean isLeft) {
      LivingEntity target = nightwarden.getTarget();
      if (target != null && !target.isDeadOrDying()) {
         double distanceToTarget = nightwarden.position().distanceTo(target.position());
         if (distanceToTarget > 15.0) {
            spawnTargetingCloneSlash(nightwarden, isLeft);
            return;
         }
      }

      spawnCloneSlash(nightwarden, isLeft);
   }

   public static void spawnCloneSlash(NightwardenBossEntity nightwarden, boolean isLeft) {
      Vec3 look = nightwarden.getLookAngle();
      Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
      Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      if (isLeft) {
         side = side.scale(-1.0);
      }

      Vec3 spawnPos = nightwarden.position().add(side.scale(4.0)).add(0.0, 0.1, 0.0);
      spawnTeleportParticles(nightwarden.level(), spawnPos);
      ScreenShake_Entity.ScreenShake(nightwarden.level(), nightwarden.position(), 15.0F, 0.04F, 6, 8);
      playSound(nightwarden, 3, 2.5F);
      playSound(nightwarden, 11, 2.5F);
      float yawOffset = isLeft ? 30.0F : -30.0F;
      NightwardenSlashCloneEntity clone = new NightwardenSlashCloneEntity(nightwarden.level(), nightwarden, isLeft, yawOffset);
      clone.setPos(spawnPos);
      clone.setMagicDamageMode(true);
      clone.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.cloneSlashesMultiplierFromBase.get().floatValue());
      clone.setHpBasedDamagePercent(EntityConfig.cloneSlashesHpDamage.get().floatValue());
      clone.setLifestealPercent(0.75F);
      nightwarden.level().addFreshEntity(clone);
   }

   public static void spawnTargetingCloneSlash(NightwardenBossEntity nightwarden, boolean isLeft) {
      LivingEntity target = nightwarden.getTarget();
      if (target != null && !target.isDeadOrDying()) {
         Vec3 look = nightwarden.getLookAngle();
         Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
         Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         if (isLeft) {
            side = side.scale(-1.0);
         }

         Vec3 spawnPos = nightwarden.position().add(side.scale(4.0)).add(0.0, 0.1, 0.0);
         spawnTeleportParticles(nightwarden.level(), spawnPos);
         ScreenShake_Entity.ScreenShake(nightwarden.level(), nightwarden.position(), 15.0F, 0.04F, 6, 8);
         playSound(nightwarden, 3, 2.5F);
         playSound(nightwarden, 11, 2.5F);
         float dynamicYawOffset = calculateCloneRotationToTarget(spawnPos, target.position(), nightwarden.getLookAngle(), isLeft);
         NightwardenSlashCloneEntity clone = new NightwardenSlashCloneEntity(nightwarden.level(), nightwarden, isLeft, dynamicYawOffset);
         clone.setPos(spawnPos);
         clone.setMagicDamageMode(true);
         clone.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.cloneSlashesMultiplierFromBase.get().floatValue());
         clone.setHpBasedDamagePercent(EntityConfig.cloneSlashesHpDamage.get().floatValue());
         clone.setLifestealPercent(0.75F);
         nightwarden.level().addFreshEntity(clone);
      } else {
         spawnCloneSlash(nightwarden, isLeft);
      }
   }

   private static float calculateCloneRotationToTarget(Vec3 clonePos, Vec3 targetPos, Vec3 bossLookAngle, boolean isLeft) {
      Vec3 cloneToTarget = targetPos.subtract(clonePos).normalize();
      Vec3 bossForward = new Vec3(bossLookAngle.x, 0.0, bossLookAngle.z).normalize();
      double dotProduct = bossForward.dot(cloneToTarget);
      Vec3 crossProduct = bossForward.cross(cloneToTarget);
      double angleRad = Math.atan2(crossProduct.y, dotProduct);
      float angleDeg = (float)Math.toDegrees(angleRad);
      float maxAngle = 60.0F;
      float minAngle = 15.0F;
      if (isLeft) {
         angleDeg = Math.max(minAngle, Math.min(maxAngle, Math.abs(angleDeg)));
      } else {
         angleDeg = -Math.max(minAngle, Math.min(maxAngle, Math.abs(angleDeg)));
      }

      return angleDeg;
   }

   public static void spawnBigSlamClone(NightwardenBossEntity nightwarden, boolean isLeft) {
      Vec3 look = nightwarden.getLookAngle();
      Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
      Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      if (isLeft) {
         side = side.scale(-1.0);
      }

      Vec3 spawnPos = nightwarden.position().add(side.scale(5.0)).add(0.0, 0.1, 0.0);
      spawnTeleportParticles(nightwarden.level(), spawnPos);
      ScreenShake_Entity.ScreenShake(nightwarden.level(), nightwarden.position(), 15.0F, 0.04F, 6, 8);
      NightwardenSlamCloneEntity slamCloneEntity = new NightwardenSlamCloneEntity(nightwarden.level(), nightwarden);
      slamCloneEntity.setPos(spawnPos);
      slamCloneEntity.setSpawnsRunes(true);
      slamCloneEntity.setLines(15.0F);
      slamCloneEntity.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.dimensionalSpikeDamageMultiplierFromBase.get().floatValue());
      nightwarden.level().addFreshEntity(slamCloneEntity);
   }

   public static void spawnDimensionalSpikeLine(NightwardenBossEntity boss, float initialOffset, float spacing, int count) {
      double yawRad = Math.toRadians((double)boss.getYRot());
      double dx = (double)(-Mth.sin((float)yawRad));
      double dz = (double)Mth.cos((float)yawRad);
      double px = dz;
      double pz = -dx;
      float damage = boss.getResurgenceScaledAttack() * EntityConfig.dimensionalSpikeDamageMultiplierFromBase.get().floatValue();
      int lateralCount = 5;
      float lateralSpacing = 1.5F;
      int centerIndex = lateralCount / 2;

      for (int i = 0; i < count; i++) {
         double distance = (double)(initialOffset + (float)i * spacing);

         for (int j = 0; j < lateralCount; j++) {
            int offsetFromCenter = Math.abs(j - centerIndex);
            int laneDelay = offsetFromCenter * 4;
            int warmup = i * 2 + laneDelay;
            double x = boss.getX() + dx * distance + px * (double)(j - centerIndex) * (double)lateralSpacing;
            double z = boss.getZ() + dz * distance + pz * (double)(j - centerIndex) * (double)lateralSpacing;
            double y = boss.getY();
            spawnDimensionalSpikes(x, y, z, boss.getYRot(), warmup, boss.level(), boss, damage);
         }
      }
   }

   private static boolean spawnDimensionalSpikes(
      double x, double y, double z, float yRot, int warmupDelayTicks, Level world, LivingEntity summoner, float damage
   ) {
      BlockPos blockpos = BlockPos.containing(x, y, z);
      boolean foundGround = false;
      double surfaceY = 0.0;

      while (blockpos.getY() > world.getMinBuildHeight()) {
         BlockPos below = blockpos.below();
         BlockState stateBelow = world.getBlockState(below);
         if (stateBelow.isFaceSturdy(world, below, Direction.UP)) {
            if (!world.isEmptyBlock(blockpos)) {
               BlockState stateAt = world.getBlockState(blockpos);
               VoxelShape shape = stateAt.getCollisionShape(world, blockpos);
               if (!shape.isEmpty()) {
                  surfaceY = shape.max(Axis.Y);
               }
            }

            foundGround = true;
            break;
         }

         blockpos = below;
      }

      if (foundGround) {
         double finalY = (double)blockpos.getY() + surfaceY;
         DimensionalSpikeEntity spike = new DimensionalSpikeEntity(world, x, finalY, z, yRot, warmupDelayTicks, damage, summoner);
         world.addFreshEntity(spike);
         return true;
      } else {
         return false;
      }
   }

   public static void applyHovering(LivingEntity entity, double preferredY, double bobDistance, double bobFrequency, boolean onGround) {
      Level level = entity.level();
      BlockPos groundPos = entity.blockPosition().below();

      while (level.isEmptyBlock(groundPos) && groundPos.getY() > level.getMinBuildHeight()) {
         groundPos = groundPos.below();
      }

      double groundY = (double)(groundPos.getY() + 1);
      double baseHoverY = groundY + preferredY;
      double time = (double)entity.tickCount * bobFrequency;
      double bobbing = bobDistance * Math.sin(time);
      double targetY = baseHoverY + bobbing;
      double deltaY = targetY - entity.getY();
      if (Math.abs(deltaY) > 0.05) {
         Vec3 motion = entity.getDeltaMovement();
         entity.setDeltaMovement(motion.x, deltaY * 0.2, motion.z);
      }

      entity.fallDistance = 0.0F;
      entity.setOnGround(onGround);
   }

   public static void spawnSpinCloneToSide(NightwardenBossEntity nightwarden, boolean isLeft) {
      Vec3 look = nightwarden.getLookAngle();
      Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
      Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      if (isLeft) {
         side = side.scale(-1.0);
      }

      Vec3 spawnPos = nightwarden.position().add(side.scale(4.0)).add(0.0, 0.1, 0.0);
      spawnTeleportParticles(nightwarden.level(), spawnPos);
      ScreenShake_Entity.ScreenShake(nightwarden.level(), nightwarden.position(), 15.0F, 0.04F, 6, 8);
      playSound(nightwarden, 4, 2.5F);
      float yawOffset = isLeft ? 20.0F : -20.0F;
      NightwardenSpinCloneEntity clone = new NightwardenSpinCloneEntity(nightwarden.level(), nightwarden, yawOffset);
      clone.setPos(spawnPos);
      clone.setRadius(2.1F);
      clone.setMovementSpeed(0.65F);
      clone.setMagicDamageMode(true);
      clone.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.spinCloneDamageMultiplierFromBase.get().floatValue());
      clone.setHpBasedDamagePercent(EntityConfig.spinClonesHpDamage.get().floatValue());
      nightwarden.level().addFreshEntity(clone);
   }

   public static void showSpinCloneWarningPath(NightwardenBossEntity nightwarden, boolean isLeft) {
      Vec3 look = nightwarden.getLookAngle();
      Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
      Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      if (isLeft) {
         side = side.scale(-1.0);
      }

      Vec3 spawnPos = nightwarden.position().add(side.scale(4.0)).add(0.0, 0.1, 0.0);
      float yawOffset = isLeft ? 20.0F : -20.0F;
      float totalYaw = nightwarden.getYRot() + yawOffset;
      float radians = (float)Math.toRadians((double)totalYaw);
      Vec3 moveDirection = new Vec3(-Math.sin((double)radians), 0.0, Math.cos((double)radians)).normalize();
      int pathLength = 30;
      float aoRadius = 2.0F;
      int particlesPerBlock = 5;
      int particlesAcrossWidth = 15;

      for (int i = 0; i < pathLength * particlesPerBlock; i++) {
         float distance = (float)i / (float)particlesPerBlock;
         Vec3 pathCenter = spawnPos.add(moveDirection.scale((double)distance));

         for (int w = 0; w < particlesAcrossWidth; w++) {
            float widthOffset = ((float)w - (float)(particlesAcrossWidth - 1) / 2.0F) * (aoRadius * 2.0F / (float)(particlesAcrossWidth - 1));
            Vec3 perpendicular = new Vec3(-moveDirection.z, 0.0, moveDirection.x).normalize();
            Vec3 basePos = pathCenter.add(perpendicular.scale((double)widthOffset));
            RandomSource random = nightwarden.level().random;
            float randomX = (random.nextFloat() - 0.5F) * 0.8F;
            float randomY = (random.nextFloat() - 0.5F) * 0.3F;
            float randomZ = (random.nextFloat() - 0.5F) * 0.8F;
            Vec3 particlePos = basePos.add((double)randomX, (double)randomY, (double)randomZ);
            MagicManager.spawnParticles(
               nightwarden.level(),
               TravelopticsParticleHelper.WARNING_PATH_RED_GLOWING_ENCHANT,
               particlePos.x,
               particlePos.y,
               particlePos.z,
               1,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
         }
      }
   }

   public static void spawnPredictiveDropSlamClone(Level level, NightwardenBossEntity boss, LivingEntity target, Vec3 offset, Vec3 trackedVelocity) {
      if (target != null && target.isAlive()) {
         Vec3 predictedTargetPos = calculateSimplePrediction(target, trackedVelocity);
         Vec3 finalTargetPos = predictedTargetPos.add(offset.x, 0.0, offset.z);
         Vec3 clonePos = new Vec3(finalTargetPos.x, target.getY() + 8.0 + offset.y, finalTargetPos.z);
         Vec3 bossPos = boss.position();
         spawnSummoningParticles(level, bossPos, finalTargetPos, clonePos);
         NightwardenDropSlamCloneEntity clone = new NightwardenDropSlamCloneEntity(level, boss);
         clone.moveTo(clonePos.x, clonePos.y, clonePos.z, boss.getYRot(), boss.getXRot());
         clone.setRadius(2.0F);
         clone.setDownwardSpeed(-0.7F);
         clone.setShouldApplyEffect(true);
         clone.setMagicDamageMode(true);
         clone.setDamage(boss.getResurgenceScaledAttack() * EntityConfig.dropCloneDamageMultiplierFromBase.get().floatValue());
         clone.setHpBasedDamagePercent(EntityConfig.dropClonesHpDamage.get().floatValue());
         level.addFreshEntity(clone);
      }
   }

   private static Vec3 calculateSimplePrediction(LivingEntity target, Vec3 trackedVelocity) {
      Vec3 currentPos = target.position();
      double speed = trackedVelocity.horizontalDistance();
      if (speed < 0.02) {
         return currentPos;
      } else {
         double predictionDistance;
         if (speed < 0.1) {
            predictionDistance = 1.0;
         } else if (speed < 0.2) {
            predictionDistance = 2.0;
         } else {
            predictionDistance = 3.0;
         }

         Vec3 direction = trackedVelocity.normalize();
         Vec3 prediction = direction.multiply(predictionDistance, 0.0, predictionDistance);
         return currentPos.add(prediction);
      }
   }

   public static void spawnDropSlamCloneOffsetWithParticles(Level level, NightwardenBossEntity boss, LivingEntity target, Vec3 offset) {
      if (target != null && target.isAlive()) {
         Vec3 clonePos = new Vec3(target.getX() + offset.x, target.getY() + 8.0 + offset.y, target.getZ() + offset.z);
         Vec3 targetPos = target.position().add(offset.x, 0.0, offset.z);
         Vec3 bossPos = boss.position();
         spawnSummoningParticles(level, bossPos, targetPos, clonePos);
         NightwardenDropSlamCloneEntity clone = new NightwardenDropSlamCloneEntity(level, boss);
         clone.moveTo(clonePos.x, clonePos.y, clonePos.z, boss.getYRot(), boss.getXRot());
         clone.setRadius(1.8F);
         clone.setDownwardSpeed(-0.7F);
         clone.setShouldApplyEffect(true);
         clone.setMagicDamageMode(true);
         clone.setDamage(boss.getResurgenceScaledAttack() * EntityConfig.dropCloneDamageMultiplierFromBase.get().floatValue());
         clone.setHpBasedDamagePercent(EntityConfig.dropClonesHpDamage.get().floatValue());
         level.addFreshEntity(clone);
      }
   }

   private static void spawnSummoningParticles(Level level, Vec3 bossPos, Vec3 targetPos, Vec3 clonePos) {
      spawnBossChargeParticles(level, bossPos);
      spawnTargetLocationParticles(level, targetPos, 40);
      spawnCloneSummoningParticles(level, clonePos);
   }

   private static void spawnBossChargeParticles(Level level, Vec3 bossPos) {
      for (int i = 0; i < 20; i++) {
         double angle = (double)i * Math.PI * 2.0 / 10.0;
         double radius = 1.5 + (double)i * 0.1;
         double height = (double)i * 0.15;
         double x = bossPos.x + Math.cos(angle) * radius;
         double y = bossPos.y + 1.0 + height;
         double z = bossPos.z + Math.sin(angle) * radius;
         double velX = -Math.cos(angle) * 0.1 + (Math.random() - 0.5) * 0.05;
         double velY = 0.15 + Math.random() * 0.1;
         double velZ = -Math.sin(angle) * 0.1 + (Math.random() - 0.5) * 0.05;
         MagicManager.spawnParticles(level, TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, y, z, 1, velX, velY, velZ, 0.3, true);
      }

      for (int i = 0; i < 8; i++) {
         double angle = Math.random() * Math.PI * 2.0;
         double radius = 0.8 + Math.random() * 0.7;
         double x = bossPos.x + Math.cos(angle) * radius;
         double y = bossPos.y + 1.2 + Math.random() * 0.8;
         double z = bossPos.z + Math.sin(angle) * radius;
         MagicManager.spawnParticles(level, TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 1, 0.0, 0.1, 0.0, 0.3, true);
      }
   }

   private static void spawnTargetLocationParticles(Level level, Vec3 targetPos, int count) {
      double radius = 1.8;

      for (int i = 0; i < count; i++) {
         double angle = (double)i * Math.PI * 2.0 / (double)count;
         double x = targetPos.x + Math.cos(angle) * radius;
         double y = targetPos.y + 0.1;
         double z = targetPos.z + Math.sin(angle) * radius;
         MagicManager.spawnParticles(level, TravelopticsParticleHelper.WARNING_PATH_RED_GLOWING_ENCHANT, x, y, z, 1, 0.0, 0.05, 0.0, 0.3, false);
      }
   }

   private static void spawnCloneSummoningParticles(Level level, Vec3 clonePos) {
      for (int ring = 0; ring < 3; ring++) {
         double ringRadius = (double)(ring + 1) * 1.2;
         int particlesInRing = 12 + ring * 4;

         for (int i = 0; i < particlesInRing; i++) {
            double angle = (double)i * Math.PI * 2.0 / (double)particlesInRing;
            double x = clonePos.x + Math.cos(angle) * ringRadius;
            double y = clonePos.y - (double)ring * 0.5;
            double z = clonePos.z + Math.sin(angle) * ringRadius;
            double velX = -Math.cos(angle) * (0.15 - (double)ring * 0.03);
            double velY = 0.2 + (double)ring * 0.1;
            double velZ = -Math.sin(angle) * (0.15 - (double)ring * 0.03);
            MagicManager.spawnParticles(level, TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, y, z, 1, velX, velY, velZ, 0.3, true);
         }
      }

      for (int i = 0; i < 15; i++) {
         double height = (double)i * 0.4;
         double spread = 0.3 + Math.random() * 0.4;
         double x = clonePos.x + (Math.random() - 0.5) * spread;
         double y = clonePos.y - 2.0 + height;
         double z = clonePos.z + (Math.random() - 0.5) * spread;
         MagicManager.spawnParticles(
            level, TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 1, 0.0, 0.15 + Math.random() * 0.1, 0.0, 0.3, true
         );
      }

      for (int i = 0; i < 25; i++) {
         double t = (double)i / 25.0;
         double angle = t * Math.PI * 4.0;
         double radius = 2.0 * (1.0 - t);
         double height = t * 3.0;
         double x = clonePos.x + Math.cos(angle) * radius;
         double y = clonePos.y - 1.5 + height;
         double z = clonePos.z + Math.sin(angle) * radius;
         double velX = -Math.sin(angle) * 0.2 - Math.cos(angle) * 0.1;
         double velY = 0.3;
         double velZ = Math.cos(angle) * 0.2 - Math.sin(angle) * 0.1;
         MagicManager.spawnParticles(level, TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, y, z, 1, velX, velY, velZ, 0.3, true);
      }

      for (int i = 0; i < 12; i++) {
         double angle = (double)i * Math.PI * 2.0 / 12.0;
         double speed = 0.3 + Math.random() * 0.2;
         double velX = Math.cos(angle) * speed;
         double velY = 0.1 + Math.random() * 0.15;
         double velZ = Math.sin(angle) * speed;
         MagicManager.spawnParticles(
            level,
            TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
            clonePos.x,
            clonePos.y,
            clonePos.z,
            1,
            velX,
            velY,
            velZ,
            0.3,
            true
         );
      }
   }

   public static void spawnEruptionAt(NightwardenBossEntity nightwarden, Vec3 pos) {
      EndEruptionEntity eruption = new EndEruptionEntity(nightwarden.level());
      eruption.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
      eruption.setWindupDuration(60);
      eruption.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.endEruptionDamageMultiplierFromBase.get().floatValue());
      nightwarden.level().addFreshEntity(eruption);
   }

   public static void spawnRandomEruptionAroundTarget(Level level, NightwardenBossEntity boss, LivingEntity target, double minDistance, double maxDistance) {
      if (target != null && target.isAlive()) {
         RandomSource random = level.getRandom();
         double angle = random.nextDouble() * 2.0 * Math.PI;
         double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);
         double offsetX = Math.cos(angle) * distance;
         double offsetZ = Math.sin(angle) * distance;
         Vec3 spawnPos = new Vec3(target.getX() + offsetX, target.getY(), target.getZ() + offsetZ);
         EndEruptionEntity eruption = new EndEruptionEntity(level);
         eruption.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, 0.0F, 0.0F);
         eruption.setWindupDuration(40);
         eruption.setDamage(boss.getResurgenceScaledAttack() * EntityConfig.endEruptionDamageMultiplierFromBase.get().floatValue());
         level.addFreshEntity(eruption);
      }
   }

   public static void spawnExplodeSpinCloneTrail(NightwardenBossEntity nightwarden, float yawOffset, int explodeDelayTicks) {
      Vec3 backOffset = nightwarden.getLookAngle().normalize().scale(-2.0);
      Vec3 spawnPos = nightwarden.position().add(backOffset);
      NightwardenExplodeCloneEntity clone = new NightwardenExplodeCloneEntity(nightwarden.level(), nightwarden, yawOffset);
      clone.setPos(spawnPos);
      clone.setRadius(6.0F);
      clone.setMagicDamage(true);
      clone.setDamage(nightwarden.getResurgenceScaledAttack() * EntityConfig.explodeSpinCloneTrailDamageMultiplierFromBase.get().floatValue());
      clone.setHpBasedDamagePercent(EntityConfig.explodeSpinCloneTrailHpDamage.get().floatValue());
      clone.setSpinClone(true);
      clone.setExplodeDelayTicks(explodeDelayTicks);
      nightwarden.level().addFreshEntity(clone);
   }

   public static void spawnDragonSpiritProjectile(NightwardenBossEntity nightwarden, double yOffset) {
      Vec3 origin = nightwarden.getEyePosition().add(0.0, yOffset, 0.0);
      DragonSpiritEntity spirit = new DragonSpiritEntity(nightwarden.level(), nightwarden);
      spirit.setMagicDamageMode(true);
      spirit.setDamage(nightwarden.getResurgenceScaledAttack() * 0.3333F);
      spirit.setHpBasedDamagePercent(EntityConfig.dragonSpiritHpDamage.get().floatValue() * 0.3333F);
      spirit.setPos(origin.add(nightwarden.getForward()).subtract(0.0, (double)(spirit.getBbHeight() / 2.0F), 0.0));
      spirit.shoot(nightwarden.getLookAngle());
      nightwarden.level().addFreshEntity(spirit);
   }

   public static void stripRandomBeneficialEffect(NightwardenBossEntity boss, LivingEntity target) {
      List<Holder<MobEffect>> beneficialEffects = target.getActiveEffects()
         .stream()
         .map(MobEffectInstance::getEffect)
         .filter(effect -> effect.value().getCategory() == MobEffectCategory.BENEFICIAL)
         .toList();
      if (!beneficialEffects.isEmpty()) {
         Holder<MobEffect> randomEffect = beneficialEffects.get(boss.getRandom().nextInt(beneficialEffects.size()));
         target.removeEffect(randomEffect);
      }
   }
}
