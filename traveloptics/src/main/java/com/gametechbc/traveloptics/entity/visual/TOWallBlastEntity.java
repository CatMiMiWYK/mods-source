package com.gametechbc.traveloptics.entity.visual;

import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TOWallBlastEntity extends Entity {
   private static final EntityDataAccessor<Float> DETECTION_WIDTH = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DETECTION_HEIGHT = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DETECTION_DEPTH = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DORMANT_TICKS = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> VELOCITY_MULTIPLIER = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> BLOCK_SCAN_COUNT = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BLOCK_SPAWN_COUNT = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DESTROY_BLOCKS = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> SCAN_RADIUS = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> SCAN_HORIZONTAL = SynchedEntityData.defineId(TOWallBlastEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int DETECTION_INTERVAL = 5;
   private static final double SPAWN_OFFSET = 0.6;
   private static final double DEBRIS_ARC_CHANCE = 0.22;
   private static final int GROUND_DUST_SAMPLES = 10;
   private boolean triggered = false;
   private int dormantTicksRemaining = 0;

   public TOWallBlastEntity(EntityType<?> type, Level level) {
      super(type, level);
   }

   public TOWallBlastEntity(
      Level level,
      Vec3 pos,
      float yRot,
      float xRot,
      float detectionWidth,
      float detectionHeight,
      float detectionDepth,
      int dormantTicks,
      float velocityMultiplier,
      int blockScanCount,
      int blockSpawnCount,
      boolean destroyBlocks,
      float scanRadius,
      boolean scanHorizontal
   ) {
      super((EntityType)TravelopticsEntities.WALL_BLAST.get(), level);
      this.setPos(pos.x, pos.y, pos.z);
      this.setYRot(yRot);
      this.setXRot(xRot);
      this.setDetectionWidth(detectionWidth);
      this.setDetectionHeight(detectionHeight);
      this.setDetectionDepth(detectionDepth);
      this.setDormantTicks(dormantTicks);
      this.setVelocityMultiplier(velocityMultiplier);
      this.setBlockScanCount(blockScanCount);
      this.setBlockSpawnCount(blockSpawnCount);
      this.setDestroyBlocks(destroyBlocks);
      this.setScanRadius(scanRadius);
      this.setScanHorizontal(scanHorizontal);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DETECTION_WIDTH, 4.0F);
      builder.define(DETECTION_HEIGHT, 3.0F);
      builder.define(DETECTION_DEPTH, 6.0F);
      builder.define(DORMANT_TICKS, 0);
      builder.define(VELOCITY_MULTIPLIER, 1.0F);
      builder.define(BLOCK_SCAN_COUNT, 16);
      builder.define(BLOCK_SPAWN_COUNT, 8);
      builder.define(DESTROY_BLOCKS, true);
      builder.define(SCAN_RADIUS, 3.0F);
      builder.define(SCAN_HORIZONTAL, false);
   }

   public float getDetectionWidth() {
      return (Float)this.entityData.get(DETECTION_WIDTH);
   }

   public void setDetectionWidth(float value) {
      this.entityData.set(DETECTION_WIDTH, Math.max(0.1F, value));
   }

   public float getDetectionHeight() {
      return (Float)this.entityData.get(DETECTION_HEIGHT);
   }

   public void setDetectionHeight(float value) {
      this.entityData.set(DETECTION_HEIGHT, Math.max(0.1F, value));
   }

   public float getDetectionDepth() {
      return (Float)this.entityData.get(DETECTION_DEPTH);
   }

   public void setDetectionDepth(float value) {
      this.entityData.set(DETECTION_DEPTH, Math.max(0.1F, value));
   }

   public int getDormantTicks() {
      return (Integer)this.entityData.get(DORMANT_TICKS);
   }

   public void setDormantTicks(int value) {
      this.entityData.set(DORMANT_TICKS, Math.max(0, value));
   }

   public float getVelocityMultiplier() {
      return (Float)this.entityData.get(VELOCITY_MULTIPLIER);
   }

   public void setVelocityMultiplier(float value) {
      this.entityData.set(VELOCITY_MULTIPLIER, Math.max(0.01F, value));
   }

   public int getBlockScanCount() {
      return (Integer)this.entityData.get(BLOCK_SCAN_COUNT);
   }

   public void setBlockScanCount(int value) {
      this.entityData.set(BLOCK_SCAN_COUNT, Math.max(1, value));
   }

   public int getBlockSpawnCount() {
      return (Integer)this.entityData.get(BLOCK_SPAWN_COUNT);
   }

   public void setBlockSpawnCount(int value) {
      this.entityData.set(BLOCK_SPAWN_COUNT, Math.max(1, value));
   }

   public boolean shouldDestroyBlocks() {
      return (Boolean)this.entityData.get(DESTROY_BLOCKS);
   }

   public void setDestroyBlocks(boolean value) {
      this.entityData.set(DESTROY_BLOCKS, value);
   }

   public float getScanRadius() {
      return (Float)this.entityData.get(SCAN_RADIUS);
   }

   public void setScanRadius(float value) {
      this.entityData.set(SCAN_RADIUS, Math.max(0.5F, value));
   }

   public boolean isScanHorizontal() {
      return (Boolean)this.entityData.get(SCAN_HORIZONTAL);
   }

   public void setScanHorizontal(boolean value) {
      this.entityData.set(SCAN_HORIZONTAL, value);
   }

   private Direction getFacing() {
      if (this.isScanHorizontal()) {
         return this.getXRot() <= -45.0F ? Direction.UP : Direction.DOWN;
      } else {
         return Direction.fromYRot((double)this.getYRot());
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.triggered) {
         if (this.tickCount % 5 == 0 && this.detectPlayer()) {
            this.triggered = true;
            this.dormantTicksRemaining = this.getDormantTicks();
            if (this.dormantTicksRemaining <= 0) {
               this.blast();
               this.discard();
            }
         }

         if (this.triggered && this.dormantTicksRemaining > 0) {
            this.dormantTicksRemaining--;
            if (this.dormantTicksRemaining <= 0) {
               this.blast();
               this.discard();
            }
         }
      }
   }

   private boolean detectPlayer() {
      Direction dir = this.getFacing();
      Vec3 origin = this.position();
      float hw = this.getDetectionWidth() / 2.0F;
      float hh = this.getDetectionHeight() / 2.0F;
      float depth = this.getDetectionDepth();

      AABB box = switch (dir) {
         case NORTH -> new AABB(
         origin.x - (double)hw,
         origin.y - (double)hh,
         origin.z - (double)depth,
         origin.x + (double)hw,
         origin.y + (double)hh,
         origin.z
      );
         case SOUTH -> new AABB(
         origin.x - (double)hw,
         origin.y - (double)hh,
         origin.z,
         origin.x + (double)hw,
         origin.y + (double)hh,
         origin.z + (double)depth
      );
         case WEST -> new AABB(
         origin.x - (double)depth,
         origin.y - (double)hh,
         origin.z - (double)hw,
         origin.x,
         origin.y + (double)hh,
         origin.z + (double)hw
      );
         case EAST -> new AABB(
         origin.x,
         origin.y - (double)hh,
         origin.z - (double)hw,
         origin.x + (double)depth,
         origin.y + (double)hh,
         origin.z + (double)hw
      );
         case UP -> new AABB(
         origin.x - (double)hw,
         origin.y,
         origin.z - (double)hw,
         origin.x + (double)hw,
         origin.y + (double)depth,
         origin.z + (double)hw
      );
         case DOWN -> new AABB(
         origin.x - (double)hw,
         origin.y - (double)depth,
         origin.z - (double)hw,
         origin.x + (double)hw,
         origin.y,
         origin.z + (double)hw
      );
         default -> throw new IncompatibleClassChangeError();
      };
      return !this.level().getEntitiesOfClass(Player.class, box, p -> !p.isCreative() && !p.isSpectator() && p.isAlive()).isEmpty();
   }

   private List<BlockPos> scanBlocks(Direction facing) {
      Vec3 origin = this.position();
      double radius = (double)this.getScanRadius();
      double radiusSq = radius * radius;
      double edgeFadeStart = radius * 0.72;
      double edgeFadeStartSq = edgeFadeStart * edgeFadeStart;
      double outlierRadius = radius * 1.3;
      double outlierRadiusSq = outlierRadius * outlierRadius;
      double outlierChance = 0.05;
      int r = (int)Math.ceil(outlierRadius);
      int cx = (int)Math.floor(origin.x);
      int cy = (int)Math.floor(origin.y);
      int cz = (int)Math.floor(origin.z);
      double backX = (double)(-facing.getStepX());
      double backY = (double)(-facing.getStepY());
      double backZ = (double)(-facing.getStepZ());
      List<BlockPos> candidates = new ArrayList<>();
      MutableBlockPos cursor = new MutableBlockPos();

      for (int dx = -r; dx <= r; dx++) {
         for (int dy = -r; dy <= r; dy++) {
            for (int dz = -r; dz <= r; dz++) {
               double distSq = (double)dx * (double)dx + (double)dy * (double)dy + (double)dz * (double)dz;
               if (!(distSq > outlierRadiusSq)) {
                  boolean withinCore = distSq <= radiusSq;
                  if (!withinCore) {
                     if (this.random.nextDouble() > outlierChance) {
                        continue;
                     }
                  } else if (distSq > edgeFadeStartSq) {
                     double dist = Math.sqrt(distSq);
                     double fadeProgress = (dist - edgeFadeStart) / (radius - edgeFadeStart);
                     if (this.random.nextDouble() < fadeProgress * 0.6) {
                        continue;
                     }
                  }

                  if (distSq > 0.0) {
                     double dist = Math.sqrt(distSq);
                     double dot = ((double)dx * backX + (double)dy * backY + (double)dz * backZ) / dist;
                     if (dot < -0.15) {
                        continue;
                     }
                  }

                  cursor.set(cx + dx, cy + dy, cz + dz);
                  BlockState state = this.level().getBlockState(cursor);
                  if (!state.isAir() && !(state.getBlock() instanceof AirBlock) && state.getFluidState().isEmpty()) {
                     candidates.add(cursor.immutable());
                  }
               }
            }
         }
      }

      return candidates;
   }

   private Vec3 buildVelocity(Direction facing, float multiplier) {
      double coneAngle = Math.toRadians(35.0 + this.random.nextDouble() * 20.0);
      double roll = this.random.nextDouble() * Math.PI * 2.0;
      double mainSpeed = (0.25 + this.random.nextDouble() * 0.55) * (double)multiplier;
      double sinCone = Math.sin(coneAngle);
      double perpA = Math.cos(roll) * sinCone;
      double perpB = Math.sin(roll) * sinCone;
      double mainComponent = Math.cos(coneAngle);
      Vec3 forward = new Vec3((double)facing.getStepX(), (double)facing.getStepY(), (double)facing.getStepZ());
      Vec3 arbitraryUp = Math.abs(forward.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
      Vec3 right = forward.cross(arbitraryUp).normalize();
      Vec3 up = right.cross(forward).normalize();
      double vx = (forward.x * mainComponent + right.x * perpA + up.x * perpB) * mainSpeed;
      double vy = (forward.y * mainComponent + right.y * perpA + up.y * perpB) * mainSpeed;
      double vz = (forward.z * mainComponent + right.z * perpA + up.z * perpB) * mainSpeed;
      if (facing.getAxis() != Axis.Y) {
         vy += (0.05 + this.random.nextDouble() * 0.15) * (double)multiplier;
         if (this.random.nextDouble() < 0.22) {
            double arcBoost = (0.4 + this.random.nextDouble() * 0.6) * (double)multiplier;
            vy += arcBoost;
            vx *= 0.55;
            vz *= 0.55;
         }
      }

      return new Vec3(vx, vy, vz);
   }

   private void blast() {
      Direction facing = this.getFacing();
      float multiplier = this.getVelocityMultiplier();
      List<BlockPos> candidates = this.scanBlocks(facing);
      Collections.shuffle(candidates, new Random(this.random.nextLong()));
      int destroyCount = Math.min(this.getBlockScanCount(), candidates.size());
      int spawnCount = Math.min(this.getBlockSpawnCount(), candidates.size());
      List<BlockPos> toDestroy = candidates.subList(0, destroyCount);
      List<BlockPos> spawnPositions = candidates.subList(0, spawnCount);
      List<BlockPos> impactPositions = candidates.subList(0, Math.max(destroyCount, spawnCount));
      List<BlockState> spawnStates = new ArrayList<>(spawnCount);

      for (BlockPos pos : spawnPositions) {
         spawnStates.add(this.level().getBlockState(pos));
      }

      if (this.shouldDestroyBlocks()) {
         for (BlockPos pos : toDestroy) {
            this.level().removeBlock(pos, false);
         }
      }

      Vec3 spawnOrigin = this.position().add((double)facing.getStepX() * 0.6, (double)facing.getStepY() * 0.6, (double)facing.getStepZ() * 0.6);

      for (int i = 0; i < spawnPositions.size(); i++) {
         BlockState state = spawnStates.get(i);
         Vec3 velocity = this.buildVelocity(facing, multiplier);
         int duration = 160 + this.random.nextInt(121);
         TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
            (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), this.level(), duration, state, true, 3, 0
         );
         flyingBlock.moveTo(spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, 0.0F, 0.0F);
         flyingBlock.setDeltaMovement(velocity.x, velocity.y, velocity.z);
         this.level().addFreshEntity(flyingBlock);
      }

      this.spawnDustCloud(spawnOrigin, facing, impactPositions);
      this.level().playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.5F, 0.8F + this.random.nextFloat() * 0.4F);
      TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 15.0F, 0.03F, 8, 0, 5, false);
   }

   private void spawnDustCloud(Vec3 spawnOrigin, Direction facing, List<BlockPos> impactPositions) {
      Vec3 forward = new Vec3((double)facing.getStepX(), (double)facing.getStepY(), (double)facing.getStepZ());
      List<Vec3> anchorPoints = new ArrayList<>();
      anchorPoints.add(spawnOrigin);
      int extraAnchors = 1 + this.random.nextInt(2);

      for (int i = 0; i < extraAnchors; i++) {
         double lateral = (this.random.nextDouble() - 0.5) * (double)this.getDetectionWidth() * 0.7;
         double forwardDist = this.random.nextDouble() * Math.min((double)this.getDetectionDepth(), (double)this.getScanRadius() * 1.6);
         Vec3 right = new Vec3((double)(-facing.getStepZ()), 0.0, (double)facing.getStepX());
         if (right.lengthSqr() < 1.0E-4) {
            right = new Vec3(1.0, 0.0, 0.0);
         }

         double ax = this.position().x + (double)facing.getStepX() * forwardDist + right.x * lateral;
         double az = this.position().z + (double)facing.getStepZ() * forwardDist + right.z * lateral;
         BlockPos ground = this.findGroundLevel(ax, this.position().y, az);
         if (ground != null) {
            anchorPoints.add(new Vec3(ax, (double)ground.getY() + 1.0, az));
         }
      }

      for (Vec3 anchor : anchorPoints) {
         int puffs = 2 + this.random.nextInt(2);

         for (int i = 0; i < puffs; i++) {
            float size = 3.5F + this.random.nextFloat() * 3.5F;
            float gravity = 0.006F + this.random.nextFloat() * 0.01F;
            int age = 55 + this.random.nextInt(35);
            double velX = forward.x * (0.06 + this.random.nextDouble() * 0.1) + (this.random.nextDouble() - 0.5) * 0.08;
            double velY = 0.05 + this.random.nextDouble() * 0.1;
            double velZ = forward.z * (0.06 + this.random.nextDouble() * 0.1) + (this.random.nextDouble() - 0.5) * 0.08;
            MagicManager.spawnParticles(
               this.level(),
               new CustomCozySmokeParticleOptions(size, gravity, age),
               anchor.x + (this.random.nextDouble() - 0.5) * 1.2,
               anchor.y + this.random.nextDouble() * 0.5,
               anchor.z + (this.random.nextDouble() - 0.5) * 1.2,
               1,
               velX,
               velY,
               velZ,
               0.0,
               false
            );
         }
      }

      for (BlockPos pos : impactPositions) {
         if (!(this.random.nextDouble() > 0.6)) {
            double px = (double)pos.getX() + 0.5;
            double py = (double)pos.getY() + 0.5;
            double pz = (double)pos.getZ() + 0.5;
            int puffs = 1 + this.random.nextInt(2);

            for (int p = 0; p < puffs; p++) {
               float size = 0.6F + this.random.nextFloat() * 0.6F;
               float gravity = 0.01F + this.random.nextFloat() * 0.014F;
               int age = 25 + this.random.nextInt(20);
               double velX = forward.x * (0.2 + this.random.nextDouble() * 0.3) + (this.random.nextDouble() - 0.5) * 0.35;
               double velY = 0.12 + this.random.nextDouble() * 0.25;
               double velZ = forward.z * (0.2 + this.random.nextDouble() * 0.3) + (this.random.nextDouble() - 0.5) * 0.35;
               MagicManager.spawnParticles(this.level(), new CustomCozySmokeParticleOptions(size, gravity, age), px, py, pz, 1, velX, velY, velZ, 0.0, false);
            }
         }
      }

      float halfWidth = this.getDetectionWidth() / 2.0F;
      float depth = Math.min(this.getDetectionDepth(), this.getScanRadius() * 2.0F);
      Vec3 rightx = new Vec3((double)(-facing.getStepZ()), 0.0, (double)facing.getStepX());
      if (rightx.lengthSqr() < 1.0E-4) {
         rightx = new Vec3(1.0, 0.0, 0.0);
      }

      for (int i = 0; i < 10; i++) {
         double lateralx = (this.random.nextDouble() - 0.5) * 2.0 * (double)halfWidth;
         double forwardDistx = this.random.nextDouble() * (double)depth;
         double sampleX = this.position().x + (double)facing.getStepX() * forwardDistx + rightx.x * lateralx;
         double sampleZ = this.position().z + (double)facing.getStepZ() * forwardDistx + rightx.z * lateralx;
         BlockPos groundPos = this.findGroundLevel(sampleX, this.position().y, sampleZ);
         if (groundPos != null) {
            float size = 0.4F + this.random.nextFloat() * 0.4F;
            float gravity = 0.014F + this.random.nextFloat() * 0.016F;
            int age = 20 + this.random.nextInt(18);
            double velX = (this.random.nextDouble() - 0.5) * 0.3;
            double velY = 0.08 + this.random.nextDouble() * 0.15;
            double velZ = (this.random.nextDouble() - 0.5) * 0.3;
            MagicManager.spawnParticles(
               this.level(),
               new CustomCozySmokeParticleOptions(size, gravity, age),
               sampleX + (this.random.nextDouble() - 0.5) * 0.6,
               (double)groundPos.getY() + 1.05,
               sampleZ + (this.random.nextDouble() - 0.5) * 0.6,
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

   private BlockPos findGroundLevel(double x, double startY, double z) {
      MutableBlockPos cursor = new MutableBlockPos((int)Math.floor(x), (int)Math.floor(startY) + 2, (int)Math.floor(z));

      for (int i = 0; i < 8; i++) {
         BlockState state = this.level().getBlockState(cursor);
         if (!state.isAir() && state.getFluidState().isEmpty()) {
            return cursor.immutable();
         }

         cursor.move(Direction.DOWN);
      }

      return null;
   }

   public boolean isInvulnerable() {
      return true;
   }

   public boolean isPickable() {
      return true;
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setDetectionWidth(tag.getFloat("DW"));
      this.setDetectionHeight(tag.getFloat("DH"));
      this.setDetectionDepth(tag.getFloat("DD"));
      this.setDormantTicks(tag.getInt("Dorm"));
      this.setVelocityMultiplier(tag.getFloat("Vel"));
      this.setBlockScanCount(tag.getInt("Scan"));
      this.setBlockSpawnCount(tag.getInt("Spawn"));
      this.setDestroyBlocks(tag.getBoolean("Destroy"));
      this.setScanRadius(tag.getFloat("Radius"));
      this.setScanHorizontal(tag.getBoolean("Horiz"));
      this.triggered = tag.getBoolean("Hit");
      this.dormantTicksRemaining = tag.getInt("DormLeft");
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("DW", this.getDetectionWidth());
      tag.putFloat("DH", this.getDetectionHeight());
      tag.putFloat("DD", this.getDetectionDepth());
      tag.putInt("Dorm", this.getDormantTicks());
      tag.putFloat("Vel", this.getVelocityMultiplier());
      tag.putInt("Scan", this.getBlockScanCount());
      tag.putInt("Spawn", this.getBlockSpawnCount());
      tag.putBoolean("Destroy", this.shouldDestroyBlocks());
      tag.putFloat("Radius", this.getScanRadius());
      tag.putBoolean("Horiz", this.isScanHorizontal());
      tag.putBoolean("Hit", this.triggered);
      tag.putInt("DormLeft", this.dormantTicksRemaining);
   }

   public static TOWallBlastEntity create(
      Level level,
      Vec3 pos,
      float yRot,
      float xRot,
      float detectionWidth,
      float detectionHeight,
      float detectionDepth,
      int dormantTicks,
      float velocityMultiplier,
      int blockScanCount,
      int blockSpawnCount,
      boolean destroyBlocks,
      float scanRadius,
      boolean scanHorizontal
   ) {
      TOWallBlastEntity entity = new TOWallBlastEntity(
         level,
         pos,
         yRot,
         xRot,
         detectionWidth,
         detectionHeight,
         detectionDepth,
         dormantTicks,
         velocityMultiplier,
         blockScanCount,
         blockSpawnCount,
         destroyBlocks,
         scanRadius,
         scanHorizontal
      );
      level.addFreshEntity(entity);
      return entity;
   }
}
