package com.gametechbc.traveloptics.entity.misc.soul_apex;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SoulApexEntity extends Entity {
   private static final int FRAME_DURATION = 4;
   private static final int MAX_FRAMES = 11;
   private static final int DEFAULT_LIFETIME = 1200;
   private static final float DEFAULT_VELOCITY_MULTIPLIER = 1.0F;
   private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID = SynchedEntityData.defineId(SoulApexEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(SoulApexEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_VELOCITY_MULTIPLIER = SynchedEntityData.defineId(SoulApexEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_ANIMATION_OFFSET = SynchedEntityData.defineId(SoulApexEntity.class, EntityDataSerializers.INT);
   private Player cachedOwner = null;

   public SoulApexEntity(EntityType<?> entityType, Level level) {
      super(entityType, level);
      this.noCulling = true;
      this.noPhysics = false;
   }

   public SoulApexEntity(Level level, double x, double y, double z) {
      this((EntityType<?>)TravelopticsEntities.SOUL_APEX.get(), level);
      this.setPos(x, y, z);
      this.setDuration(1200);
      this.setVelocityMultiplier(1.0F);
      this.setAnimationOffset(this.random.nextInt(1000));
      this.applyRandomSpreadVelocity();
   }

   public SoulApexEntity(Level level, double x, double y, double z, Player owner) {
      this(level, x, y, z);
      this.setOwner(owner);
   }

   public SoulApexEntity(Level level, double x, double y, double z, Player owner, int duration) {
      this(level, x, y, z, owner);
      this.setDuration(duration);
   }

   public SoulApexEntity(Level level, double x, double y, double z, Player owner, float velocityMultiplier) {
      this(level, x, y, z, owner);
      this.setVelocityMultiplier(velocityMultiplier);
      this.applyRandomSpreadVelocity();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_OWNER_UUID, Optional.empty());
      builder.define(DATA_DURATION, 1200);
      builder.define(DATA_VELOCITY_MULTIPLIER, 1.0F);
      builder.define(DATA_ANIMATION_OFFSET, 0);
   }

   private void applyRandomSpreadVelocity() {
      float multiplier = this.getVelocityMultiplier();
      double xVel = (this.random.nextDouble() * 0.4 - 0.2) * (double)multiplier;
      double yVel = (this.random.nextDouble() * 0.3 + 0.1) * (double)multiplier;
      double zVel = (this.random.nextDouble() * 0.4 - 0.2) * (double)multiplier;
      this.setDeltaMovement(xVel, yVel, zVel);
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getDuration()) {
         this.discard();
      } else {
         Vec3 motion = this.getDeltaMovement();
         if (!this.isNoGravity()) {
            this.setDeltaMovement(motion.add(0.0, -0.03, 0.0));
         }

         if (!this.level().noCollision(this.getBoundingBox())) {
            this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
         }

         this.move(MoverType.SELF, this.getDeltaMovement());
         float friction = 0.98F;
         if (this.onGround()) {
            BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
            friction = this.level().getBlockState(pos).getFriction(this.level(), pos, this) * 0.98F;
         }

         this.setDeltaMovement(this.getDeltaMovement().multiply((double)friction, 0.98, (double)friction));
         if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0));
         }
      }
   }

   public int getCurrentFrame() {
      int totalTicks = this.tickCount + this.getAnimationOffset();
      return totalTicks / 4 % 11;
   }

   public int getAnimationOffset() {
      return (Integer)this.entityData.get(DATA_ANIMATION_OFFSET);
   }

   public void setAnimationOffset(int offset) {
      this.entityData.set(DATA_ANIMATION_OFFSET, offset);
   }

   @Nullable
   public Player getOwner() {
      if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
         return this.cachedOwner;
      } else {
         Optional<UUID> ownerUUID = (Optional<UUID>)this.entityData.get(DATA_OWNER_UUID);
         if (ownerUUID.isPresent()
            && this.level() instanceof ServerLevel serverLevel
            && serverLevel.getEntity(ownerUUID.get()) instanceof Player player
            && player.isAlive()) {
            this.cachedOwner = player;
            return this.cachedOwner;
         } else {
            return null;
         }
      }
   }

   public void setOwner(@Nullable Player owner) {
      if (owner != null) {
         this.entityData.set(DATA_OWNER_UUID, Optional.of(owner.getUUID()));
         this.cachedOwner = owner;
      } else {
         this.entityData.set(DATA_OWNER_UUID, Optional.empty());
         this.cachedOwner = null;
      }
   }

   public boolean isOwner(Player player) {
      Player owner = this.getOwner();
      return owner != null && owner.equals(player);
   }

   public int getDuration() {
      return (Integer)this.entityData.get(DATA_DURATION);
   }

   public void setDuration(int duration) {
      this.entityData.set(DATA_DURATION, Math.max(1, duration));
   }

   public float getVelocityMultiplier() {
      return (Float)this.entityData.get(DATA_VELOCITY_MULTIPLIER);
   }

   public void setVelocityMultiplier(float multiplier) {
      this.entityData.set(DATA_VELOCITY_MULTIPLIER, Math.max(0.1F, multiplier));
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

   protected void readAdditionalSaveData(CompoundTag compound) {
      if (compound.hasUUID("OwnerUUID")) {
         this.entityData.set(DATA_OWNER_UUID, Optional.of(compound.getUUID("OwnerUUID")));
      }

      if (compound.contains("Duration")) {
         this.setDuration(compound.getInt("Duration"));
      }

      if (compound.contains("VelocityMultiplier")) {
         this.setVelocityMultiplier(compound.getFloat("VelocityMultiplier"));
      }

      if (compound.contains("AnimationOffset")) {
         this.setAnimationOffset(compound.getInt("AnimationOffset"));
      }
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      Optional<UUID> ownerUUID = (Optional<UUID>)this.entityData.get(DATA_OWNER_UUID);
      if (ownerUUID.isPresent()) {
         compound.putUUID("OwnerUUID", ownerUUID.get());
      }

      compound.putInt("Duration", this.getDuration());
      compound.putFloat("VelocityMultiplier", this.getVelocityMultiplier());
      compound.putInt("AnimationOffset", this.getAnimationOffset());
   }
}
