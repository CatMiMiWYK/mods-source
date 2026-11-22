package com.gametechbc.traveloptics.entity.visual.attack_indicator;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

public class AttackIndicatorPathEntity extends Entity {
   private static final EntityDataAccessor<Float> DATA_LENGTH = SynchedEntityData.defineId(AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_WIDTH = SynchedEntityData.defineId(AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AttackIndicatorPathEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Float> DATA_OUTER_ALPHA = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_INNER_ALPHA = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> DATA_FADE_IN = SynchedEntityData.defineId(AttackIndicatorPathEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_FADE_OUT = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> DATA_FOLLOW_OWNER = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> DATA_FOLLOW_DIRECTION = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Float> DATA_PIVOT_OFFSET_X = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_PIVOT_OFFSET_Z = SynchedEntityData.defineId(
      AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_FIXED_YAW = SynchedEntityData.defineId(AttackIndicatorPathEntity.class, EntityDataSerializers.FLOAT);
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private Entity cachedOwner;

   public AttackIndicatorPathEntity(EntityType<AttackIndicatorPathEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
   }

   public AttackIndicatorPathEntity(EntityType<AttackIndicatorPathEntity> entityType, Level level, float initialYaw) {
      super(entityType, level);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
      this.setYRot(initialYaw);
      this.yRotO = initialYaw;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_LENGTH, 10.0F);
      builder.define(DATA_WIDTH, 2.0F);
      builder.define(DATA_COLOR, 16711680);
      builder.define(DATA_DURATION, 100);
      builder.define(DATA_OUTER_ALPHA, 0.2F);
      builder.define(DATA_INNER_ALPHA, 0.35F);
      builder.define(DATA_FOLLOW_OWNER, false);
      builder.define(DATA_FOLLOW_DIRECTION, false);
      builder.define(DATA_PIVOT_OFFSET_X, 0.0F);
      builder.define(DATA_PIVOT_OFFSET_Z, 0.0F);
      builder.define(DATA_FADE_IN, false);
      builder.define(DATA_FADE_OUT, false);
      builder.define(DATA_FIXED_YAW, 0.0F);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putInt("Age", this.tickCount);
      compound.putInt("Duration", this.getDuration());
      compound.putFloat("Length", this.getLength());
      compound.putFloat("Width", this.getWidth());
      compound.putInt("Color", this.getColor());
      compound.putBoolean("FollowOwner", this.shouldFollowOwner());
      compound.putBoolean("FollowDirection", this.shouldFollowDirection());
      compound.putFloat("PivotOffsetX", this.getPivotOffsetX());
      compound.putFloat("PivotOffsetZ", this.getPivotOffsetZ());
      compound.putFloat("OuterAlpha", this.getOuterAlpha());
      compound.putFloat("InnerAlpha", this.getInnerAlpha());
      if (this.ownerUUID != null) {
         compound.putUUID("Owner", this.ownerUUID);
      }

      compound.putBoolean("FadeIn", this.shouldFadeIn());
      compound.putBoolean("FadeOut", this.shouldFadeOut());
      compound.putFloat("FixedYaw", this.getFixedYaw());
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.tickCount = compound.getInt("Age");
      if (compound.contains("Duration")) {
         this.setDuration(compound.getInt("Duration"));
      }

      if (compound.contains("Length")) {
         this.setLength(compound.getFloat("Length"));
      }

      if (compound.contains("Width")) {
         this.setWidth(compound.getFloat("Width"));
      }

      if (compound.contains("Color")) {
         this.setColor(compound.getInt("Color"));
      }

      if (compound.contains("FollowOwner")) {
         this.setFollowOwner(compound.getBoolean("FollowOwner"));
      }

      if (compound.contains("FollowDirection")) {
         this.setFollowDirection(compound.getBoolean("FollowDirection"));
      }

      if (compound.contains("PivotOffsetX")) {
         this.setPivotOffsetX(compound.getFloat("PivotOffsetX"));
      }

      if (compound.contains("PivotOffsetZ")) {
         this.setPivotOffsetZ(compound.getFloat("PivotOffsetZ"));
      }

      if (compound.contains("OuterAlpha")) {
         this.setOuterAlpha(compound.getFloat("OuterAlpha"));
      }

      if (compound.contains("InnerAlpha")) {
         this.setInnerAlpha(compound.getFloat("InnerAlpha"));
      }

      if (compound.hasUUID("Owner")) {
         this.ownerUUID = compound.getUUID("Owner");
      }

      if (compound.contains("FadeIn")) {
         this.setFadeIn(compound.getBoolean("FadeIn"));
      }

      if (compound.contains("FadeOut")) {
         this.setFadeOut(compound.getBoolean("FadeOut"));
      }

      if (compound.contains("FixedYaw")) {
         this.setFixedYaw(compound.getFloat("FixedYaw"));
      }
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getDuration()) {
         this.discard();
      } else {
         if (this.shouldFollowOwner()) {
            Entity owner = this.getOwner();
            if (owner != null && owner.isAlive()) {
               this.updatePositionAndRotation(owner);
            }
         } else if (!this.shouldFollowDirection()) {
            float locked = this.getFixedYaw();
            this.setYRot(locked);
            this.yRotO = locked;
         }

         this.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   private void updatePositionAndRotation(Entity owner) {
      float offsetX = this.getPivotOffsetX();
      float offsetZ = this.getPivotOffsetZ();
      if (this.shouldFollowDirection()) {
         float targetYaw = owner.getYRot();
         this.yRotO = this.getYRot();
         float currentYaw = this.getYRot();
         float yawDiff = Mth.wrapDegrees(targetYaw - currentYaw);
         float newYaw = currentYaw + yawDiff * 0.3F;
         this.setYRot(newYaw);
         float yawRad = newYaw * (float) (Math.PI / 180.0);
         double cosYaw = Math.cos((double)yawRad);
         double sinYaw = Math.sin((double)yawRad);
         double rotatedX = (double)offsetX * cosYaw - (double)offsetZ * sinYaw;
         double rotatedZ = (double)offsetX * sinYaw + (double)offsetZ * cosYaw;
         double targetX = owner.getX() + rotatedX;
         double targetY = owner.getY();
         double targetZ = owner.getZ() + rotatedZ;
         double newX = Mth.lerp(0.7, this.getX(), targetX);
         double newY = Mth.lerp(0.7, this.getY(), targetY);
         double newZ = Mth.lerp(0.7, this.getZ(), targetZ);
         this.setPos(newX, newY, newZ);
         this.xo = Mth.lerp(0.7, this.xo, owner.xo + rotatedX);
         this.yo = Mth.lerp(0.7, this.yo, owner.yo);
         this.zo = Mth.lerp(0.7, this.zo, owner.zo + rotatedZ);
      } else {
         double targetX = owner.getX() + (double)offsetX;
         double targetY = owner.getY();
         double targetZ = owner.getZ() + (double)offsetZ;
         double newX = Mth.lerp(0.7, this.getX(), targetX);
         double newY = Mth.lerp(0.7, this.getY(), targetY);
         double newZ = Mth.lerp(0.7, this.getZ(), targetZ);
         this.setPos(newX, newY, newZ);
         this.xo = Mth.lerp(0.7, this.xo, owner.xo + (double)offsetX);
         this.yo = Mth.lerp(0.7, this.yo, owner.yo);
         this.zo = Mth.lerp(0.7, this.zo, owner.zo + (double)offsetZ);
      }
   }

   public void setLength(float length) {
      this.getEntityData().set(DATA_LENGTH, Math.max(0.0F, length));
   }

   public float getLength() {
      return (Float)this.getEntityData().get(DATA_LENGTH);
   }

   public void setWidth(float width) {
      this.getEntityData().set(DATA_WIDTH, Math.max(0.0F, width));
   }

   public float getWidth() {
      return (Float)this.getEntityData().get(DATA_WIDTH);
   }

   public void setColor(int hexColor) {
      this.getEntityData().set(DATA_COLOR, hexColor);
   }

   public int getColor() {
      return (Integer)this.getEntityData().get(DATA_COLOR);
   }

   public float[] getRGBColor() {
      int color = this.getColor();
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   public void setDuration(int duration) {
      this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
   }

   public int getDuration() {
      return (Integer)this.getEntityData().get(DATA_DURATION);
   }

   public void setOuterAlpha(float alpha) {
      this.getEntityData().set(DATA_OUTER_ALPHA, Mth.clamp(alpha, 0.0F, 1.0F));
   }

   public float getOuterAlpha() {
      return (Float)this.getEntityData().get(DATA_OUTER_ALPHA);
   }

   public void setInnerAlpha(float alpha) {
      this.getEntityData().set(DATA_INNER_ALPHA, Mth.clamp(alpha, 0.0F, 1.0F));
   }

   public float getInnerAlpha() {
      return (Float)this.getEntityData().get(DATA_INNER_ALPHA);
   }

   public void setFollowOwner(boolean follow) {
      this.getEntityData().set(DATA_FOLLOW_OWNER, follow);
   }

   public boolean shouldFollowOwner() {
      return (Boolean)this.getEntityData().get(DATA_FOLLOW_OWNER);
   }

   public void setFollowDirection(boolean follow) {
      this.getEntityData().set(DATA_FOLLOW_DIRECTION, follow);
   }

   public boolean shouldFollowDirection() {
      return (Boolean)this.getEntityData().get(DATA_FOLLOW_DIRECTION);
   }

   public void setPivotOffsetX(float offset) {
      this.getEntityData().set(DATA_PIVOT_OFFSET_X, offset);
   }

   public float getPivotOffsetX() {
      return (Float)this.getEntityData().get(DATA_PIVOT_OFFSET_X);
   }

   public void setPivotOffsetZ(float offset) {
      this.getEntityData().set(DATA_PIVOT_OFFSET_Z, offset);
   }

   public float getPivotOffsetZ() {
      return (Float)this.getEntityData().get(DATA_PIVOT_OFFSET_Z);
   }

   public void setFadeIn(boolean fadeIn) {
      this.getEntityData().set(DATA_FADE_IN, fadeIn);
   }

   public boolean shouldFadeIn() {
      return (Boolean)this.getEntityData().get(DATA_FADE_IN);
   }

   public void setFadeOut(boolean fadeOut) {
      this.getEntityData().set(DATA_FADE_OUT, fadeOut);
   }

   public boolean shouldFadeOut() {
      return (Boolean)this.getEntityData().get(DATA_FADE_OUT);
   }

   public float getFadeMultiplier(float partialTicks) {
      float progress = ((float)this.tickCount + partialTicks) / (float)this.getDuration();
      float multiplier = 1.0F;
      if (this.shouldFadeIn() && progress < 0.1F) {
         multiplier *= progress / 0.1F;
      }

      if (this.shouldFadeOut() && progress > 0.95F) {
         multiplier *= (1.0F - progress) / 0.05F;
      }

      return Mth.clamp(multiplier, 0.0F, 1.0F);
   }

   public void setOwner(@Nullable Entity owner) {
      if (owner != null) {
         this.ownerUUID = owner.getUUID();
         this.cachedOwner = owner;
      }
   }

   @Nullable
   public Entity getOwner() {
      if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
         return this.cachedOwner;
      } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
         this.cachedOwner = serverLevel.getEntity(this.ownerUUID);
         return this.cachedOwner;
      } else {
         return null;
      }
   }

   @Nullable
   public UUID getOwnerUUID() {
      return this.ownerUUID;
   }

   public void setDimensions(float length, float width) {
      this.setLength(length);
      this.setWidth(width);
   }

   public void setAlpha(float outerAlpha, float innerAlpha) {
      this.setOuterAlpha(outerAlpha);
      this.setInnerAlpha(innerAlpha);
   }

   public void setOwnerBehavior(boolean followOwner, boolean followDirection) {
      this.setFollowOwner(followOwner);
      this.setFollowDirection(followDirection);
   }

   public void setPivotOffset(float forward, float side) {
      this.setPivotOffsetZ(forward);
      this.setPivotOffsetX(side);
   }

   public void setFading(boolean fadeIn, boolean fadeOut) {
      this.setFadeIn(fadeIn);
      this.setFadeOut(fadeOut);
   }

   public void setFixedYaw(float yaw) {
      this.getEntityData().set(DATA_FIXED_YAW, yaw);
      this.setYRot(yaw);
      this.yRotO = yaw;
   }

   public float getFixedYaw() {
      return (Float)this.getEntityData().get(DATA_FIXED_YAW);
   }

   public void refreshDimensions() {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      super.refreshDimensions();
      this.setPos(x, y, z);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushedByFluid(FluidType type) {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean isPickable() {
      return false;
   }
}
