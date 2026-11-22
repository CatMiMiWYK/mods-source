package com.gametechbc.traveloptics.entity.misc.stack_entity;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class StackEntity extends Entity {
   private static final EntityDataAccessor<Integer> STACK_COUNT = SynchedEntityData.defineId(StackEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> STACK_NAME = SynchedEntityData.defineId(StackEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(StackEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(StackEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Float> Y_OFFSET = SynchedEntityData.defineId(StackEntity.class, EntityDataSerializers.FLOAT);
   private Entity cachedTarget = null;
   private int lastUpdateTick = -1;

   public StackEntity(EntityType<?> type, Level world) {
      super(type, world);
      this.noCulling = true;
      this.noPhysics = true;
   }

   public StackEntity(Level world, Entity target, String stackName, int initialStacks, int color, float yOffset) {
      this((EntityType<?>)TravelopticsEntities.STACK.get(), world);
      this.setTargetUUID(target.getUUID());
      this.setStackName(stackName);
      this.setStackCount(initialStacks);
      this.setColor(color);
      this.setYOffset(yOffset);
      this.updatePosition(target);
      this.cachedTarget = target;
      this.noCulling = true;
      this.noPhysics = true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(STACK_COUNT, 1);
      builder.define(STACK_NAME, "");
      builder.define(COLOR, 16777215);
      builder.define(TARGET_UUID, Optional.empty());
      builder.define(Y_OFFSET, 0.5F);
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= 600) {
         this.discard();
      } else {
         boolean shouldUpdate = this.tickCount - this.lastUpdateTick >= 1;
         Entity target = this.getTargetEntity();
         if (target != null && !target.isRemoved()) {
            if (shouldUpdate) {
               this.updatePosition(target);
               this.lastUpdateTick = this.tickCount;
            }

            if (this.getStackCount() <= 0) {
               this.discard();
            }
         } else {
            this.discard();
         }
      }
   }

   private void updatePosition(Entity target) {
      double x = target.getX();
      double y = target.getY() + (double)target.getBbHeight() + (double)this.getYOffset();
      double z = target.getZ();
      this.setPos(x, y, z);
      this.cachedTarget = target;
   }

   @Nullable
   private Entity getTargetEntity() {
      if (this.cachedTarget != null && !this.cachedTarget.isRemoved()) {
         return this.cachedTarget;
      } else {
         Optional<UUID> targetUUID = this.getTargetUUID();
         if (targetUUID.isPresent()) {
            if (this.level() instanceof ServerLevel serverLevel) {
               Entity entity = serverLevel.getEntity(targetUUID.get());
               if (entity != null) {
                  this.cachedTarget = entity;
                  return entity;
               }
            } else {
               for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(32.0))) {
                  if (entity.getUUID().equals(targetUUID.get())) {
                     this.cachedTarget = entity;
                     return entity;
                  }
               }
            }
         }

         this.cachedTarget = null;
         return null;
      }
   }

   public void addStacks(int amount) {
      this.setStackCount(Math.min(this.getStackCount() + amount, 999));
   }

   public void removeStacks(int amount) {
      this.setStackCount(Math.max(this.getStackCount() - amount, 0));
   }

   public void setMaxStacks() {
      this.setStackCount(1000);
   }

   public int getStackCount() {
      return (Integer)this.entityData.get(STACK_COUNT);
   }

   public void setStackCount(int count) {
      this.entityData.set(STACK_COUNT, Math.max(0, Math.min(count, 1000)));
   }

   public String getStackName() {
      return (String)this.entityData.get(STACK_NAME);
   }

   public void setStackName(String name) {
      this.entityData.set(STACK_NAME, name);
   }

   public int getColor() {
      return (Integer)this.entityData.get(COLOR);
   }

   public void setColor(int color) {
      this.entityData.set(COLOR, color);
   }

   public Optional<UUID> getTargetUUID() {
      return (Optional<UUID>)this.entityData.get(TARGET_UUID);
   }

   public void setTargetUUID(UUID uuid) {
      this.entityData.set(TARGET_UUID, Optional.of(uuid));
   }

   public float getYOffset() {
      return (Float)this.entityData.get(Y_OFFSET);
   }

   public void setYOffset(float offset) {
      this.entityData.set(Y_OFFSET, offset);
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 4096.0;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setStackCount(tag.getInt("StackCount"));
      this.setStackName(tag.getString("StackName"));
      this.setColor(tag.getInt("Color"));
      this.setYOffset(tag.getFloat("YOffset"));
      if (tag.hasUUID("TargetUUID")) {
         this.setTargetUUID(tag.getUUID("TargetUUID"));
      }

      this.lastUpdateTick = tag.getInt("LastUpdateTick");
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("StackCount", this.getStackCount());
      tag.putString("StackName", this.getStackName());
      tag.putInt("Color", this.getColor());
      tag.putFloat("YOffset", this.getYOffset());
      tag.putInt("LastUpdateTick", this.lastUpdateTick);
      this.getTargetUUID().ifPresent(uuid -> tag.putUUID("TargetUUID", uuid));
   }

   public static void addStacksToEntity(Entity target, String stackName, int amount, int color, float yOffset) {
      if (!target.level().isClientSide) {
         StackEntity existing = findStackEntityByTarget(target, stackName);
         if (existing != null) {
            existing.addStacks(amount);
         } else {
            StackEntity newStack = new StackEntity(target.level(), target, stackName, amount, color, yOffset);
            target.level().addFreshEntity(newStack);
         }
      }
   }

   public static boolean removeStacksFromEntity(Entity target, String stackName, int amount) {
      StackEntity existing = findStackEntityByTarget(target, stackName);
      if (existing != null) {
         existing.removeStacks(amount);
         return true;
      } else {
         return false;
      }
   }

   public static int getStackCountFromEntity(Entity target, String stackName) {
      StackEntity existing = findStackEntityByTarget(target, stackName);
      return existing != null ? existing.getStackCount() : 0;
   }

   public static boolean clearStacksFromEntity(Entity target, String stackName) {
      StackEntity existing = findStackEntityByTarget(target, stackName);
      if (existing != null) {
         existing.discard();
         return true;
      } else {
         return false;
      }
   }

   public static List<Entity> scanForStackedEntities(Level world, double centerX, double centerY, double centerZ, double radius, String stackName) {
      if (world.isClientSide) {
         return new ArrayList<>();
      } else {
         AABB scanArea = new AABB(centerX - radius, centerY - radius, centerZ - radius, centerX + radius, centerY + radius, centerZ + radius);
         List<Entity> stackedEntities = new ArrayList<>();

         for (StackEntity stackEntity : world.getEntitiesOfClass(StackEntity.class, scanArea)) {
            if (stackEntity.getStackName().equals(stackName) && stackEntity.getStackCount() > 0) {
               Entity targetEntity = stackEntity.getTargetEntity();
               if (targetEntity != null && !targetEntity.isRemoved()) {
                  double distanceSquared = targetEntity.distanceToSqr(centerX, centerY, centerZ);
                  if (distanceSquared <= radius * radius) {
                     stackedEntities.add(targetEntity);
                  }
               }
            }
         }

         return stackedEntities;
      }
   }

   public static List<StackEntity.StackScanResult> scanForStackedEntitiesDetailed(
      Level world, double centerX, double centerY, double centerZ, double radius, String stackName
   ) {
      if (world.isClientSide) {
         return new ArrayList<>();
      } else {
         AABB scanArea = new AABB(centerX - radius, centerY - radius, centerZ - radius, centerX + radius, centerY + radius, centerZ + radius);
         List<StackEntity.StackScanResult> results = new ArrayList<>();

         for (StackEntity stackEntity : world.getEntitiesOfClass(StackEntity.class, scanArea)) {
            if (stackEntity.getStackName().equals(stackName) && stackEntity.getStackCount() > 0) {
               Entity targetEntity = stackEntity.getTargetEntity();
               if (targetEntity != null && !targetEntity.isRemoved()) {
                  double distanceSquared = targetEntity.distanceToSqr(centerX, centerY, centerZ);
                  if (distanceSquared <= radius * radius) {
                     results.add(new StackEntity.StackScanResult(targetEntity, stackEntity.getStackCount(), Math.sqrt(distanceSquared), stackEntity));
                  }
               }
            }
         }

         return results;
      }
   }

   private static StackEntity findStackEntityByTarget(Entity target, String stackName) {
      AABB searchBox = new AABB(
         target.getX() - 2.0, target.getY() - 1.0, target.getZ() - 2.0, target.getX() + 2.0, target.getY() + 5.0, target.getZ() + 2.0
      );
      List<StackEntity> stacks = target.level().getEntitiesOfClass(StackEntity.class, searchBox);
      return stacks.stream()
         .filter(stack -> stack.getTargetUUID().isPresent())
         .filter(stack -> stack.getTargetUUID().get().equals(target.getUUID()))
         .filter(stack -> stack.getStackName().equals(stackName))
         .findFirst()
         .orElse(null);
   }

   public static class StackScanResult {
      private final Entity entity;
      private final int stackCount;
      private final double distance;
      private final StackEntity stackEntity;

      public StackScanResult(Entity entity, int stackCount, double distance, StackEntity stackEntity) {
         this.entity = entity;
         this.stackCount = stackCount;
         this.distance = distance;
         this.stackEntity = stackEntity;
      }

      public Entity getEntity() {
         return this.entity;
      }

      public int getStackCount() {
         return this.stackCount;
      }

      public double getDistance() {
         return this.distance;
      }

      public StackEntity getStackEntity() {
         return this.stackEntity;
      }
   }
}
